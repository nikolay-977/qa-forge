package bankforge.base;

import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import bankforge.api.QaForgeClient;
import bankforge.support.QaForgeTestSupport;
import ru.qaforge.config.TestConfig;
import ru.qaforge.config.TestConfigProvider;
import ru.qaforge.listener.FailureArtifactProvider;
import ru.qaforge.listener.FailureArtifacts;
import ru.qaforge.listener.TestFailureWatcher;

import java.util.List;

@ExtendWith(TestFailureWatcher.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseQaForgeApiTest implements FailureArtifactProvider {

    private static final Logger log = LoggerFactory.getLogger(BaseQaForgeApiTest.class);

    protected final TestConfig config = TestConfigProvider.get();
    protected Playwright playwright;
    protected QaForgeClient client;

    @BeforeAll
    void setUpAll() {
        playwright = Playwright.create();
    }

    @BeforeEach
    void setUpClient(TestInfo testInfo) {
        QaForgeTestSupport.assumeAppAvailable();
        log.info("Старт API-теста QA Forge: {}", testInfo.getDisplayName());
        client = new QaForgeClient(playwright);
    }

    @AfterEach
    void tearDownClient(TestInfo testInfo) {
        log.info("Завершение API-теста QA Forge: {}", testInfo.getDisplayName());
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
        if (client == null) {
            return FailureArtifacts.empty();
        }
        return FailureArtifacts.apiAndSql(client.api().exchanges(), collectSqlQueries());
    }

    protected List<String> collectSqlQueries() {
        return List.of();
    }
}
