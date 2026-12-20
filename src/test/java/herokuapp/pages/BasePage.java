package herokuapp.pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.WaitUntilState;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.playwright.factory.config.TestConfig;
import ru.playwright.factory.config.TestConfigProvider;
import ru.playwright.factory.core.AbstractPage;

/**
 * Базовый Page Object для сайта https://the-internet.herokuapp.com/.
 *
 * <p>Навигация выполняется с {@link WaitUntilState#COMMIT} и последующим ожиданием
 * {@link LoadState#DOMCONTENTLOADED} с ограниченным таймаутом: отдельные страницы
 * подтягивают тяжёлые сторонние скрипты, из-за чего полное ожидание загрузки может
 * надолго зависать. При сетевом таймауте навигация повторяется.
 */
public abstract class BasePage<T extends BasePage<T>> extends AbstractPage {

    private static final Logger log = LoggerFactory.getLogger(BasePage.class);
    private static final TestConfig CONFIG = TestConfigProvider.get();
    public static final String BASE_URL = CONFIG.herokuappUrl();

    private static final int NAVIGATION_ATTEMPTS = 3;
    private static final double NAVIGATION_TIMEOUT_MS = CONFIG.navigationTimeoutMs();

    private boolean fastRoutesConfigured;

    /** Путь страницы относительно {@link #BASE_URL}. */
    protected abstract String path();

    @SuppressWarnings("unchecked")
    @Step("Открываю страницу '{this.name}'")
    public T open() {
        String url = BASE_URL + path();
        log.info("Открываю страницу '{}': {}", name, url);
        navigateWithRetry(url);
        return (T) this;
    }

    @Override
    public T assertOpened() {
        super.assertOpened();
        return (T) this;
    }

    @Override
    public T assertClosed() {
        super.assertClosed();
        return (T) this;
    }

    /**
     * Отключает тяжёлые и необязательные для тестов ресурсы, которые сайт
     * периодически отдаёт очень медленно.
     *
     * <ul>
     *   <li>аналитический скрипт Optimizely — не нужен ни одной странице;</li>
     *   <li>{@code jquery-ui.js}, TinyMCE и {@code app.css} — самые тяжёлые файлы,
     *       Heroku периодически отдаёт их десятки секунд.</li>
     * </ul>
     */
    private void configureFastRoutes() {
        if (fastRoutesConfigured) {
            return;
        }
        fastRoutesConfigured = true;
        page.route("**/js/vendor/298279967.js", route -> route.abort());
        page.route("**/js/vendor/jquery-ui-1.11.4/jquery-ui.js", route -> route.abort());
        page.route("**/js/vendor/tinymce/**", route -> route.abort());
        page.route("**/css/app.css", route -> route.abort());
    }

    /**
     * Переход на абсолютный URL: сначала пробуем дождаться DOMContentLoaded,
     * а при сетевом таймауте (медленный ответ Heroku) повторяем переход
     * до эвента commit — сама страница уже пришла, ресурсы догрузятся позже
     * и будут дожданы обычными проверками/действиями.
     */
    protected void navigateWithRetry(String url) {
        configureFastRoutes();
        PlaywrightException lastError = null;
        for (int attempt = 1; attempt <= NAVIGATION_ATTEMPTS; attempt++) {
            try {
                page.navigate(url, new Page.NavigateOptions()
                        .setWaitUntil(WaitUntilState.DOMCONTENTLOADED)
                        .setTimeout(NAVIGATION_TIMEOUT_MS));
                return;
            } catch (PlaywrightException e) {
                lastError = e;
            }
        }
        for (int attempt = 1; attempt <= NAVIGATION_ATTEMPTS; attempt++) {
            try {
                page.navigate(url, new Page.NavigateOptions()
                        .setWaitUntil(WaitUntilState.COMMIT)
                        .setTimeout(NAVIGATION_TIMEOUT_MS));
                return;
            } catch (PlaywrightException e) {
                lastError = e;
            }
        }
        if (lastError != null) {
            throw lastError;
        }
    }
}
