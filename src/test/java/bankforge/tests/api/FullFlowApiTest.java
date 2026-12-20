package bankforge.tests.api;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import bankforge.base.BaseQaForgeApiTest;
import bankforge.support.QaForgeWorkflow;

import java.math.BigDecimal;

@Epic("QA Forge API")
@Feature("Полный процесс оформления ипотеки")
class FullFlowApiTest extends BaseQaForgeApiTest {

    @Test
    @DisplayName("Сквозной сценарий: от заявки до перечисления средств продавцу")
    @Story("Полный цикл сделки")
    @Severity(SeverityLevel.BLOCKER)
    void completeMortgageFlow() {
        QaForgeWorkflow.FinishedDeal finished = QaForgeWorkflow.completeFullFlow(client, "APARTMENT",
                "г. Москва, ул. Сквозная, д. 15", new BigDecimal("7500000"));

        client.getApplication(finished.applicationId())
                .assertStatus(200)
                .assertJsonPath("status", "COMPLETED")
                .assertJsonPath("deal.status", "COMPLETED")
                .assertJsonArraySize("documents", QaForgeWorkflow.ALL_DOCUMENTS.size())
                .assertJsonArraySize("documentRequirements", QaForgeWorkflow.ALL_DOCUMENTS.size())
                .assertJsonArraySize("creditApprovals", 2);

        client.getManagerDeal(finished.dealId())
                .assertStatus(200)
                .assertJsonPath("status", "COMPLETED")
                .assertJsonPath("applicationId", finished.applicationId())
                .assertJsonArrayNotEmpty("events");

        client.listSellerDeals(1)
                .assertStatus(200)
                .assertJsonArrayFieldContains("id", finished.dealId());
    }

    @Test
    @DisplayName("Полный цикл проходит для земельного участка")
    @Story("Полный цикл сделки")
    @Severity(SeverityLevel.CRITICAL)
    void completeFlowForLand() {
        QaForgeWorkflow.FinishedDeal finished = QaForgeWorkflow.completeFullFlow(client, "LAND",
                "Владимирская обл., уч. 16", new BigDecimal("2100000"));

        client.getSellerDeal(finished.dealId())
                .assertStatus(200)
                .assertJsonPath("status", "COMPLETED")
                .assertJsonPath("propertyType", "LAND");
    }

    @Test
    @DisplayName("Полный цикл проходит для строительства дома")
    @Story("Полный цикл сделки")
    @Severity(SeverityLevel.CRITICAL)
    void completeFlowForHouseConstruction() {
        QaForgeWorkflow.FinishedDeal finished = QaForgeWorkflow.completeFullFlow(client, "HOUSE_CONSTRUCTION",
                "Ярославская обл., участок 17", new BigDecimal("3800000"));

        client.getApplication(finished.applicationId())
                .assertStatus(200)
                .assertJsonPath("propertyType", "HOUSE_CONSTRUCTION")
                .assertJsonPath("status", "COMPLETED");
    }

    @Test
    @DisplayName("Повторная регистрация права после завершения сделки отклоняется с 400")
    @Story("Статусная модель сделки")
    @Severity(SeverityLevel.NORMAL)
    void registerRightAfterCompletionReturns400() {
        QaForgeWorkflow.FinishedDeal finished = QaForgeWorkflow.completeFullFlow(client, "APARTMENT",
                "г. Москва, ул. Завершённая, д. 18", new BigDecimal("3200000"));

        client.registerRight(finished.dealId())
                .assertStatus(400)
                .assertBodyContains("Недопустимый статус сделки");
    }
}
