package bankforge.tests.demo;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import bankforge.base.BaseQaForgeApiTest;
import bankforge.support.QaForgeTestSupport;
import bankforge.support.QaForgeWorkflow;
import ru.qaforge.db.DatabaseClient;
import ru.qaforge.db.DatabaseClients;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@EnabledIfSystemProperty(named = "defect.demo", matches = "true")
@Tag("defect-demo")
@Epic("QA Forge — демонстрация дефектов")
@Feature("PostgreSQL: вложения при падении")
class DefectDemoDatabaseTest extends BaseQaForgeApiTest {

    private DatabaseClients databases;

    @BeforeEach
    void setUpDatabases() {
        QaForgeTestSupport.assumePostgresAvailable();
        databases = DatabaseClients.fromProperties(QaForgeTestSupport.databaseProperties());
    }

    @AfterEach
    void tearDownDatabases() {
        if (databases != null) {
            databases.close();
        }
    }

    @Override
    protected List<String> collectSqlQueries() {
        return databases == null ? List.of() : databases.queries();
    }

    @Test
    @DisplayName("ДЕМО ДЕФЕКТА БД: запрос к несуществующей колонке approved_limit падает при выполнении")
    @Description("Намеренно падающий кейс для демонстрации вложений Allure: "
            + "SQL-запрос падает при выполнении (колонка approved_limit отсутствует в схеме БД), "
            + "а выполненный запрос прикрепляется вложением «SQL запрос».")
    @Story("БД покупателя")
    @Severity(SeverityLevel.CRITICAL)
    void queryToMissingColumnShouldFailAndAttachSql() {
        int applicationId = QaForgeWorkflow.createApplication(client, "APARTMENT",
                "г. Москва, ул. Демо-дефекта БД, д. 1", new BigDecimal("4800000"));

        DatabaseClient buyerDb = databases.database("buyer");
        buyerDb.query(
                "SELECT id, status, approved_limit FROM applications WHERE id = :id",
                Map.of("id", applicationId));
    }
}
