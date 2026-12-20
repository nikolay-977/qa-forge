package ru.playwright.factory.element;

import com.microsoft.playwright.Download;
import com.microsoft.playwright.Page;
import io.qameta.allure.Step;
import ru.playwright.factory.annotation.ElementTitle;

import java.nio.file.Path;
import java.util.function.Consumer;

/**
 * Ссылка на скачивание файла. Наследник {@link UiElement}.
 * Позволяет инициировать скачивание, получить {@link Download} и сохранить файл.
 */
@ElementTitle("Ссылка на скачивание")
public class DownloadLink extends UiElement<DownloadLink> {

    /**
     * Кликает по ссылке и ожидает событие скачивания.
     *
     * @return объект {@link Download} для дальнейшей работы
     */
    @Step("Пользователь скачивает файл через [{this.elementTitle}]")
    public Download download() {
        return page().waitForDownload(() -> locator.click());
    }

    /**
     * Кликает по ссылке и сохраняет скачанный файл по указанному пути.
     *
     * @param target путь для сохранения
     */
    @Step("Пользователь скачивает файл через [{this.elementTitle}] в '{0}'")
    public DownloadLink downloadTo(Path target) {
        page().waitForDownload(() -> locator.click()).saveAs(target);
        return self();
    }

    /**
     * Кликает по ссылке, ожидает скачивание и обрабатывает его переданным колбэком.
     */
    @Step("Пользователь скачивает файл через [{this.elementTitle}] и обрабатывает его")
    public DownloadLink downloadAndDo(Consumer<Download> handler) {
        Download d = page().waitForDownload(() -> locator.click());
        handler.accept(d);
        return self();
    }

    private Page page() {
        return locator.page();
    }
}