package ru.qaforge.listener;

import io.qameta.allure.Allure;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.opentest4j.TestAbortedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.qaforge.api.ApiExchange;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public class TestFailureWatcher implements BeforeEachCallback, AfterTestExecutionCallback {

    private static final Logger log = LoggerFactory.getLogger(TestFailureWatcher.class);

    @Override
    public void beforeEach(ExtensionContext context) {
        TestLogCollector.clear();
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        Optional<Throwable> failure = context.getExecutionException()
                .filter(error -> !(error instanceof TestAbortedException));
        if (failure.isEmpty()) {
            return;
        }
        log.debug("Тест '{}' завершился с ошибкой: {}", context.getDisplayName(), failure.get().getMessage());
        attachFailureArtifacts(context, failure.get());
        TestLogCollector.clear();
    }

    private void attachFailureArtifacts(ExtensionContext context, Throwable failure) {
        attachLog(context, failure);
        FailureArtifacts artifacts = FailureArtifacts.empty();
        try {
            Object instance = context.getTestInstance().orElse(null);
            if (instance instanceof FailureArtifactProvider provider) {
                artifacts = provider.collectFailureArtifacts();
            }
        } catch (Exception e) {
            attachText("Ошибка сбора артефактов теста", e.toString());
        }
        attachUrl(artifacts.url());
        attachScreenshot(artifacts.screenshot());
        attachApiExchanges(artifacts.apiExchanges());
        attachSqlQueries(artifacts.sqlQueries());
        attachFile("Видео", "video/webm", artifacts.videoPath(), "webm");
        attachTrace(artifacts.tracePath());
    }

    private void attachLog(ExtensionContext context, Throwable failure) {
        try {
            StringWriter stackTrace = new StringWriter();
            failure.printStackTrace(new PrintWriter(stackTrace));
            String content = "Тест: " + context.getDisplayName()
                    + System.lineSeparator()
                    + "Ошибка: " + failure
                    + System.lineSeparator()
                    + System.lineSeparator()
                    + stackTrace
                    + System.lineSeparator()
                    + "--- ЛОГ ---"
                    + System.lineSeparator()
                    + TestLogCollector.get();
            Allure.addAttachment("Лог теста", "text/plain", content);
        } catch (Exception e) {
            attachText("Ошибка прикрепления лога", e.toString());
        }
    }

    private void attachUrl(String url) {
        if (url == null || url.isBlank()) {
            return;
        }
        try {
            Allure.link("Ссылка: " + url, "url", url);
        } catch (Exception e) {
            attachText("Ошибка прикрепления URL", e.toString());
        }
    }

    private void attachTrace(Path tracePath) {
        if (tracePath == null || !Files.isRegularFile(tracePath)) {
            return;
        }
        attachFile("Playwright trace", "application/zip", tracePath, "zip");
        attachText("Как открыть Playwright trace", traceInstructions(tracePath));
    }

    private String traceInstructions(Path tracePath) {
        String localPath = tracePath.toAbsolutePath().toString();
        String fileName = tracePath.getFileName().toString();
        String unpackedDir = "trace-" + fileName.replace(".zip", "");
        return "Вложение «Playwright trace» — это zip-архив с трассой падения Playwright.\n"
                + "\n"
                + "Как скачать и просмотреть:\n"
                + "1. В отчёте Allure откройте вложение «Playwright trace» и скачайте файл (zip) в каталог, "
                + "например ~/Downloads.\n"
                + "2. При необходимости распакуйте архив:\n"
                + "   unzip ~/Downloads/" + fileName + " -d ~/Downloads/" + unpackedDir + "\n"
                + "3. Откройте трассу в просмотрщике Playwright:\n"
                + "   npx playwright show-trace ~/Downloads/" + fileName + "\n"
                + "   Вариант без установки Node.js: откройте https://trace.playwright.dev "
                + "и перетащите скачанный zip-файл в окно браузера.\n"
                + "\n"
                + "Файл трассы на машине, где запускался тест: " + localPath + "\n"
                + "Быстрый просмотр локального файла: npx playwright show-trace \"" + localPath + "\"";
    }


    private void attachScreenshot(byte[] screenshot) {
        if (screenshot == null || screenshot.length == 0) {
            return;
        }
        try {
            Allure.addAttachment("Скриншот", "image/png", new ByteArrayInputStream(screenshot), "png");
        } catch (Exception e) {
            attachText("Ошибка прикрепления скриншота", e.toString());
        }
    }

    private void attachApiExchanges(List<ApiExchange> exchanges) {
        if (exchanges == null || exchanges.isEmpty()) {
            return;
        }
        for (int i = 0; i < exchanges.size(); i++) {
            ApiExchange exchange = exchanges.get(i);
            String suffix = exchanges.size() > 1 ? " #" + (i + 1) : "";
            attachText("API запрос" + suffix, exchange.request());
            attachText("API ответ" + suffix, exchange.response());
        }
    }

    private void attachSqlQueries(List<String> queries) {
        if (queries == null || queries.isEmpty()) {
            return;
        }
        for (int i = 0; i < queries.size(); i++) {
            String suffix = queries.size() > 1 ? " #" + (i + 1) : "";
            attachText("SQL запрос" + suffix, queries.get(i));
        }
    }

    private void attachFile(String name, String contentType, Path path, String extension) {
        if (path == null || !Files.isRegularFile(path)) {
            return;
        }
        try (InputStream stream = Files.newInputStream(path)) {
            Allure.addAttachment(name, contentType, stream, extension);
        } catch (Exception e) {
            attachText("Ошибка прикрепления '" + name + "'", e.toString());
        }
    }

    private void attachText(String name, String content) {
        try {
            Allure.addAttachment(name, "text/plain", content == null ? "" : content);
        } catch (Exception ignored) {
        }
    }
}
