package herokuapp.tests;

import herokuapp.base.BaseTest;
import herokuapp.pages.BasicAuthPage;
import herokuapp.pages.DigestAuthPage;
import herokuapp.pages.SecureFileDownloadPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.playwright.factory.core.PlaywrightPageFactory;

class AuthPagesTest extends BaseTest {

    @BeforeEach
    void setUpAuthContext() {
        replaceContext(defaultContextOptions()
                .setHttpCredentials(config.herokuappBasicUsername(), config.herokuappBasicPassword()));
    }

    @Test
    @DisplayName("Basic Auth — страница открывается с валидными учётными данными")
    void basicAuth() {
        BasicAuthPage pageObject = PlaywrightPageFactory.create(page, BasicAuthPage.class);
        pageObject.open().assertOpened();
    }

    @Test
    @DisplayName("Digest Authentication — страница открывается с валидными учётными данными")
    void digestAuth() {
        DigestAuthPage pageObject = PlaywrightPageFactory.create(page, DigestAuthPage.class);
        pageObject.open().assertOpened();
    }

    @Test
    @DisplayName("Secure File Download — страница открывается с валидными учётными данными")
    void secureFileDownload() {
        SecureFileDownloadPage pageObject =
                PlaywrightPageFactory.create(page, SecureFileDownloadPage.class);
        pageObject.open().assertOpened();
    }
}
