package bankforge.tests.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import bankforge.api.QaForgeClient;
import bankforge.support.QaForgeTestSupport;
import ru.qaforge.ui.BaseUiTest;

public abstract class BaseQaForgeUiTest extends BaseUiTest {

    protected QaForgeClient api;

    @BeforeEach
    void setUpQaForge() {
        QaForgeTestSupport.assumeAppAvailable();
        api = new QaForgeClient(playwright);
    }

    @AfterEach
    void tearDownQaForge() {
        if (api != null) {
            api.close();
        }
    }
}
