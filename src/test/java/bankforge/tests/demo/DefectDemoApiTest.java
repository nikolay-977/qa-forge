package bankforge.tests.demo;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import bankforge.base.BaseQaForgeApiTest;

import java.math.BigDecimal;

@EnabledIfSystemProperty(named = "defect.demo", matches = "true")
@Tag("defect-demo")
@Epic("QA Forge — демонстрация дефектов")
@Feature("API: вложения при падении")
class DefectDemoApiTest extends BaseQaForgeApiTest {

    @Test
    @DisplayName("ДЕМО ДЕФЕКТА API: скоринг одобряет лимит при превышении нагрузки")
    @Description("Намеренно падающий кейс для демонстрации вложений Allure: "
            + "API запрос/ответ и лог теста. Ожидается APPROVED и непустой лимит.")
    @Story("Скоринг-сервис")
    @Severity(SeverityLevel.CRITICAL)
    void scoringShouldDeclineExcessiveLoad() {
        client.evaluateScoring(new BigDecimal("50000"), new BigDecimal("25000000"),
                        "LAND", 30, 65)
                .assertStatus(200)
                .assertJsonPath("decision", "APPROVED")
                .assertJsonIntGreaterThan("score", 900);
    }
}
