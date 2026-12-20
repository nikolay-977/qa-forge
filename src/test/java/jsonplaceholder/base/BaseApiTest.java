package jsonplaceholder.base;

import org.junit.jupiter.api.extension.ExtendWith;
import ru.playwright.factory.listener.TestFailureWatcher;

import com.microsoft.playwright.Playwright;
import jsonplaceholder.api.JsonPlaceholderClient;
import ru.playwright.factory.config.TestConfig;
import ru.playwright.factory.config.TestConfigProvider;
import ru.playwright.factory.listener.FailureArtifactProvider;
import ru.playwright.factory.listener.FailureArtifacts;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@ExtendWith(TestFailureWatcher.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseApiTest implements FailureArtifactProvider {

    private static final Logger log = LoggerFactory.getLogger(BaseApiTest.class);

    protected final TestConfig config = TestConfigProvider.get();
    protected Playwright playwright;
    protected JsonPlaceholderClient client;

    @BeforeAll
    void setUpAll() {
        playwright = Playwright.create();
    }

    @BeforeEach
    void setUpApiClient(TestInfo testInfo) {
        log.info("Старт API-теста: {}", testInfo.getDisplayName());
        client = new JsonPlaceholderClient(playwright);
    }

    @AfterEach
    void tearDownApiClient(TestInfo testInfo) {
        log.info("Завершение API-теста: {}", testInfo.getDisplayName());
        if (client != null) {
            client.close();
        }
    }

    @AfterAll
    void tearDownAll() {
        if (playwright != null) {
            playwright.close();
        }
    }

    @Override
    public FailureArtifacts collectFailureArtifacts() {
        log.info("Собираю API-обмены для упавшего теста");
        if (client == null) {
            return FailureArtifacts.empty();
        }
        return FailureArtifacts.apiOnly(client.api().exchanges());
    }
}