package ru.playwright.factory.ui;

import org.junit.jupiter.api.extension.ExtendWith;
import ru.playwright.factory.listener.TestFailureWatcher;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import com.microsoft.playwright.Video;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.playwright.factory.config.TestConfig;
import ru.playwright.factory.config.TestConfigProvider;
import ru.playwright.factory.listener.FailureArtifactProvider;
import ru.playwright.factory.listener.FailureArtifacts;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@ExtendWith(TestFailureWatcher.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseUiTest implements FailureArtifactProvider {

    private static final Logger log = LoggerFactory.getLogger(BaseUiTest.class);

    protected final TestConfig config = TestConfigProvider.get();
    protected Playwright playwright;
    protected Browser browser;
    protected BrowserContext context;
    protected Page page;

    private boolean tracingStarted;
    private boolean failureArtifactsCollected;
    private Video activeVideo;

    @BeforeAll
    void setUpAll() {
        log.info("Запускаю браузер '{}' (headless={})", config.browser(), config.headless());
        PlaywrightAssertions.setDefaultAssertionTimeout(config.assertionTimeoutMs());
        playwright = Playwright.create();
        browser = launchBrowser();
    }

    private Browser launchBrowser() {
        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions()
                .setHeadless(config.headless());
        return switch (config.browser().toLowerCase(Locale.ROOT)) {
            case "firefox" -> playwright.firefox().launch(options);
            case "webkit" -> playwright.webkit().launch(options);
            case "chromium" -> playwright.chromium().launch(options);
            default -> throw new IllegalArgumentException(
                    "Неподдерживаемый браузер: " + config.browser());
        };
    }

    @BeforeEach
    void setUp(TestInfo testInfo) {
        log.info("Старт UI-теста: {}", testInfo.getDisplayName());
        newContext(defaultContextOptions());
    }

    protected Browser.NewContextOptions defaultContextOptions() {
        return new Browser.NewContextOptions()
                .setViewportSize(config.viewportWidth(), config.viewportHeight());
    }

    protected void replaceContext(Browser.NewContextOptions options) {
        if (context != null) {
            cleanupContext(context);
        }
        newContext(options);
    }

    protected BrowserContext newContext(Browser.NewContextOptions options) {
        failureArtifactsCollected = false;
        if (config.videoEnabled()) {
            Path videoDir = artifactsDir().resolve("videos");
            createDirectories(videoDir);
            options.setRecordVideoDir(videoDir);
            options.setRecordVideoSize(config.viewportWidth(), config.viewportHeight());
        }
        context = browser.newContext(options);
        log.info("Создан контекст браузера (video={}, trace={})", config.videoEnabled(), config.traceEnabled());
        if (config.traceEnabled()) {
            context.tracing().start(new Tracing.StartOptions()
                    .setScreenshots(true)
                    .setSnapshots(true)
                    .setSources(true));
            tracingStarted = true;
        }
        page = context.newPage();
        activeVideo = page.video();
        page.setDefaultTimeout(config.defaultTimeoutMs());
        page.setDefaultNavigationTimeout(config.navigationTimeoutMs());
        return context;
    }

    @AfterEach
    void tearDown(TestInfo testInfo) {
        log.info("Завершение UI-теста: {}", testInfo.getDisplayName());
        if (context != null) {
            cleanupContext(context);
        }
    }

    protected void cleanupContext(BrowserContext ctx) {
        if (ctx == null) {
            return;
        }
        log.info("Закрываю контекст браузера");
        boolean current = ctx == context;
        if (current && tracingStarted) {
            try {
                ctx.tracing().stop();
            } catch (Exception ignored) {
            }
            tracingStarted = false;
        }
        Video video = current ? activeVideo : null;
        try {
            ctx.close();
        } catch (Exception ignored) {
        }
        if (current) {
            if (video != null && !failureArtifactsCollected) {
                try {
                    video.delete();
                } catch (Exception ignored) {
                }
            }
            activeVideo = null;
            context = null;
            page = null;
        }
    }

    @AfterAll
    void tearDownAll() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    @Override
    public FailureArtifacts collectFailureArtifacts() {
        log.info("Собираю артефакты падения UI-теста");
        failureArtifactsCollected = true;
        String currentUrl = null;
        byte[] screenshot = null;
        Path videoPath = null;
        Path tracePath = null;
        if (page != null) {
            try {
                if (!page.isClosed()) {
                    currentUrl = page.url();
                    screenshot = page.screenshot(new Page.ScreenshotOptions().setFullPage(true));
                }
            } catch (Exception ignored) {
            }
        }
        Video video = activeVideo != null ? activeVideo : (page != null ? page.video() : null);
        if (context != null) {
            if (tracingStarted) {
                try {
                    if (config.traceEnabled()) {
                        tracePath = artifactsDir().resolve("traces/test-" + UUID.randomUUID() + ".zip");
                        createDirectories(tracePath.getParent());
                        context.tracing().stop(new Tracing.StopOptions().setPath(tracePath));
                    } else {
                        context.tracing().stop();
                    }
                } catch (Exception ignored) {
                    tracePath = null;
                }
                tracingStarted = false;
            }
            try {
                context.close();
            } catch (Exception ignored) {
            }
            if (video != null) {
                try {
                    videoPath = video.path();
                } catch (Exception ignored) {
                }
            }
            activeVideo = null;
            context = null;
            page = null;
        }
        return new FailureArtifacts(currentUrl, screenshot, videoPath, tracePath, List.of());
    }

    private Path artifactsDir() {
        return Path.of(config.artifactsDir());
    }

    private void createDirectories(Path dir) {
        try {
            Files.createDirectories(dir);
        } catch (Exception e) {
            throw new IllegalStateException("Не удалось создать каталог артефактов: " + dir, e);
        }
    }
}