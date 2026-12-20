package bankforge.tests.api;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import bankforge.base.BaseQaForgeApiTest;

import java.math.BigDecimal;

@Epic("QA Forge API")
@Feature("Скоринг-сервис")
class ScoringApiTest extends BaseQaForgeApiTest {

    @Test
    @DisplayName("Высокий доход и умеренная нагрузка дают решение APPROVED")
    @Story("Расчёт скоринга")
    @Severity(SeverityLevel.BLOCKER)
    void evaluateApproved() {
        client.evaluateScoring(new BigDecimal("200000"), new BigDecimal("3000000"),
                        "APARTMENT", 20, 35)
                .assertStatus(200)
                .assertJsonPath("decision", "APPROVED")
                .assertJsonPath("score", 840)
                .assertJsonPath("preliminaryLimit", 12000000)
                .assertJsonStringNotEmpty("reason");
    }

    @Test
    @DisplayName("Средние показатели дают решение MANUAL_REVIEW")
    @Story("Расчёт скоринга")
    @Severity(SeverityLevel.CRITICAL)
    void evaluateManualReview() {
        client.evaluateScoring(new BigDecimal("90000"), new BigDecimal("20000000"),
                        "LAND", 20, 65)
                .assertStatus(200)
                .assertJsonPath("decision", "MANUAL_REVIEW")
                .assertJsonPath("score", 680)
                .assertJsonPath("preliminaryLimit", 4050000);
    }

    @Test
    @DisplayName("Низкий доход и высокая нагрузка дают решение DECLINED с нулевым лимитом")
    @Story("Расчёт скоринга")
    @Severity(SeverityLevel.CRITICAL)
    void evaluateDeclined() {
        client.evaluateScoring(new BigDecimal("50000"), new BigDecimal("25000000"),
                        "LAND", 30, 65)
                .assertStatus(200)
                .assertJsonPath("decision", "DECLINED")
                .assertJsonPath("score", 470)
                .assertJsonPath("preliminaryLimit", 0);
    }

    @Test
    @DisplayName("Скоринг для строительства дома применяет корректный множитель лимита")
    @Story("Расчёт скоринга")
    @Severity(SeverityLevel.NORMAL)
    void evaluateHouseConstruction() {
        client.evaluateScoring(new BigDecimal("160000"), new BigDecimal("4000000"),
                        "HOUSE_CONSTRUCTION", 15, 40)
                .assertStatus(200)
                .assertJsonPath("decision", "APPROVED")
                .assertJsonPath("preliminaryLimit", 9600000);
    }

    @Test
    @DisplayName("Нулевой доход отклоняется с 400")
    @Story("Валидация запроса")
    @Severity(SeverityLevel.NORMAL)
    void zeroIncomeReturns400() {
        client.evaluateScoring(BigDecimal.ZERO, new BigDecimal("3000000"), "APARTMENT", 20, 35)
                .assertStatus(400)
                .assertBodyContains("monthlyIncome");
    }

    @Test
    @DisplayName("Неподдерживаемый тип недвижимости отклоняется с 400")
    @Story("Валидация запроса")
    @Severity(SeverityLevel.NORMAL)
    void unsupportedPropertyTypeReturns400() {
        client.evaluateScoring(new BigDecimal("150000"), new BigDecimal("3000000"), "GARAGE", 20, 35)
                .assertStatus(400)
                .assertBodyContains("Неподдерживаемый тип недвижимости");
    }

    @Test
    @DisplayName("Некорректный возраст заёмщика отклоняется с 400")
    @Story("Валидация запроса")
    @Severity(SeverityLevel.NORMAL)
    void invalidAgeReturns400() {
        client.evaluateScoring(new BigDecimal("150000"), new BigDecimal("3000000"), "APARTMENT", 20, 17)
                .assertStatus(400)
                .assertBodyContains("age");
    }

    @Test
    @DisplayName("Некорректный срок кредита отклоняется с 400")
    @Story("Валидация запроса")
    @Severity(SeverityLevel.NORMAL)
    void invalidTermReturns400() {
        client.evaluateScoring(new BigDecimal("150000"), new BigDecimal("3000000"), "APARTMENT", 51, 35)
                .assertStatus(400)
                .assertBodyContains("termYears");
    }
}
