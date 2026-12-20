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
@Feature("Кабинет менеджера")
class ManagerApiTest extends BaseQaForgeApiTest {

    @Test
    @DisplayName("Менеджер запрашивает документы по умолчанию для новой заявки")
    @Story("Запрос документов")
    @Severity(SeverityLevel.CRITICAL)
    void requestDefaultDocuments() {
        int applicationId = QaForgeWorkflow.createApplication(client, "APARTMENT",
                "г. Москва, ул. Менеджерская, д. 1", new BigDecimal("5000000"));

        client.requestDocuments(applicationId, null, null)
                .assertStatus(200)
                .assertJsonPath("status", "DOCUMENTS_REQUESTED")
                .assertJsonArraySize("documentRequirements", QaForgeWorkflow.ALL_DOCUMENTS.size())
                .assertJsonArrayFieldContains("documentRequirements", "docType", "PASSPORT")
                .assertJsonArrayFieldContains("documentRequirements", "required", true);
    }

    @Test
    @DisplayName("Менеджер проходит цепочку одобрений до окончательного решения")
    @Story("Одобрение лимита")
    @Severity(SeverityLevel.BLOCKER)
    void managerApprovalChain() {
        int applicationId = QaForgeWorkflow.createApplicationWithDocuments(client, "APARTMENT",
                "г. Москва, ул. Одобренная, д. 2", new BigDecimal("7000000"));

        client.approvePreliminary(applicationId, new BigDecimal("6500000"), "Предварительно одобрено")
                .assertStatus(200)
                .assertJsonPath("status", "PRELIMINARY_APPROVED");

        client.checkParticipants(applicationId)
                .assertStatus(200)
                .assertJsonPath("status", "PARTICIPANTS_CHECKED");

        client.legalCheck(applicationId)
                .assertStatus(200)
                .assertJsonPath("status", "LEGAL_CHECKED");

        client.approveFinal(applicationId, new BigDecimal("6000000"), "Финально одобрено")
                .assertStatus(200)
                .assertJsonPath("status", "FINAL_APPROVED")
                .assertJsonArraySize("creditApprovals", 2)
                .assertJsonArrayFieldContains("creditApprovals", "approvalType", "PRELIMINARY")
                .assertJsonArrayFieldContains("creditApprovals", "approvalType", "FINAL")
                .assertJsonArrayFieldContains("creditApprovals", "decision", "APPROVED");
    }

    @Test
    @DisplayName("Предварительное одобрение недоступно, пока загружены не все документы")
    @Story("Проверка комплектности документов")
    @Severity(SeverityLevel.CRITICAL)
    void preliminaryApprovalRequiresAllDocuments() {
        int applicationId = QaForgeWorkflow.createApplication(client, "APARTMENT",
                "г. Москва, ул. Неполная, д. 3", new BigDecimal("5000000"));

        client.requestDocuments(applicationId, QaForgeWorkflow.ALL_DOCUMENTS, "Полный пакет")
                .assertStatus(200);
        client.uploadDocument(applicationId, "PASSPORT", "passport.pdf", "data")
                .assertStatus(200);

        client.approvePreliminary(applicationId, new BigDecimal("5000000"), "Рано")
                .assertStatus(400)
                .assertJsonStringNotEmpty("error");
    }

    @Test
    @DisplayName("Недопустимый переход статуса заявки отклоняется с 400")
    @Story("Статусная модель заявки")
    @Severity(SeverityLevel.CRITICAL)
    void invalidApplicationTransitionReturns400() {
        int applicationId = QaForgeWorkflow.createApplication(client, "LAND",
                "Тверская обл., уч. 4", new BigDecimal("2000000"));

        client.legalCheck(applicationId)
                .assertStatus(400)
                .assertBodyContains("Недопустимый статус заявки");

        client.createDeal(applicationId, 1, "69:01:000001", new BigDecimal("2000000"))
                .assertStatus(400)
                .assertBodyContains("Недопустимый статус заявки");
    }

    @Test
    @DisplayName("Менеджер создаёт сделку по окончательно одобренной заявке")
    @Story("Создание сделки")
    @Severity(SeverityLevel.BLOCKER)
    void createDealAfterFinalApproval() {
        int applicationId = QaForgeWorkflow.createFinalApprovedApplication(client, "HOUSE_CONSTRUCTION",
                "Псковская обл., участок 5", new BigDecimal("9000000"));

        client.createDeal(applicationId, 1, "60:01:123456", new BigDecimal("8500000"))
                .assertStatus(200)
                .assertJsonPath("status", "SELLER_INVITED")
                .assertJsonPath("applicationId", applicationId)
                .assertJsonPath("sellerId", 1)
                .assertJsonPath("cadastralNumber", "60:01:123456")
                .assertJsonPath("amount", 8500000)
                .assertJsonIntGreaterThan("id", 0);

        client.getApplication(applicationId)
                .assertStatus(200)
                .assertJsonPath("status", "DEAL_CREATED");
    }

    @Test
    @DisplayName("Создание сделки с несуществующим продавцом возвращает 404")
    @Story("Создание сделки")
    @Severity(SeverityLevel.NORMAL)
    void createDealWithUnknownSellerReturns404() {
        int applicationId = QaForgeWorkflow.createFinalApprovedApplication(client, "APARTMENT",
                "г. Москва, ул. Продавцова, д. 6", new BigDecimal("5000000"));

        client.createDeal(applicationId, 999_999, "77:01:999999", new BigDecimal("5000000"))
                .assertStatus(404)
                .assertBodyContains("Продавец не найден");
    }

    @Test
    @DisplayName("Список заявок менеджера содержит созданную заявку")
    @Story("Список заявок")
    @Severity(SeverityLevel.NORMAL)
    void managerApplicationsListContainsCreated() {
        int applicationId = QaForgeWorkflow.createApplication(client, "APARTMENT",
                "г. Москва, ул. Списочная, д. 7", new BigDecimal("3000000"));

        client.listManagerApplications()
                .assertStatus(200)
                .assertJsonArrayFieldContains("id", applicationId);
    }

    @Test
    @DisplayName("Список сделок менеджера содержит созданную сделку")
    @Story("Список сделок")
    @Severity(SeverityLevel.NORMAL)
    void managerDealsListContainsCreated() {
        long dealId = QaForgeWorkflow.createDealInvitedToSeller(client, "APARTMENT",
                "г. Москва, ул. Сделочная, д. 8", new BigDecimal("4000000"));

        client.listManagerDeals()
                .assertStatus(200)
                .assertJsonArrayFieldContains("id", dealId);

        client.getManagerDeal(dealId)
                .assertStatus(200)
                .assertJsonPath("status", "SELLER_INVITED")
                .assertJsonArrayNotEmpty("events");
    }

    @Test
    @DisplayName("Оформление сделки до принятия продавцом отклоняется с 400")
    @Story("Статусная модель сделки")
    @Severity(SeverityLevel.NORMAL)
    void executeBeforeSellerAcceptReturns400() {
        long dealId = QaForgeWorkflow.createDealInvitedToSeller(client, "LAND",
                "Рязанская обл., уч. 9", new BigDecimal("1500000"));

        client.executeDeal(dealId)
                .assertStatus(400)
                .assertBodyContains("Недопустимый статус сделки");
    }

    @Test
    @DisplayName("Предварительное одобрение без лимита отклоняется с 400")
    @Story("Валидация одобрения")
    @Severity(SeverityLevel.NORMAL)
    void preliminaryApprovalWithoutLimitReturns400() {
        int applicationId = QaForgeWorkflow.createApplicationWithDocuments(client, "APARTMENT",
                "г. Москва, ул. Безлимитная, д. 10", new BigDecimal("5000000"));

        client.approvePreliminary(applicationId, null, "Без лимита")
                .assertStatus(400);
    }
}
