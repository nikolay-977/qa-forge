package bankforge.tests.ui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.microsoft.playwright.Download;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import bankforge.pages.ManagerCabinetPage;
import bankforge.support.QaForgeWorkflow;
import ru.qaforge.core.PlaywrightPageFactory;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Epic("QA Forge UI")
@Feature("Кабинет менеджера")
class ManagerCabinetUiTest extends BaseQaForgeUiTest {

    private ManagerCabinetPage managerPage;

    @BeforeEach
    void precondition() {
        managerPage = PlaywrightPageFactory.create(page, ManagerCabinetPage.class);
        managerPage.open();
    }

    @Test
    @DisplayName("Менеджер запрашивает документы по новой заявке через UI")
    @Story("Запрос документов")
    @Severity(SeverityLevel.CRITICAL)
    void requestDocumentsThroughUi() {
        String address = "г. Москва, ул. Менеджер-UI, д. " + (System.nanoTime() % 1000);
        int applicationId = QaForgeWorkflow.createApplication(api, "APARTMENT", address,
                new BigDecimal("5000000"));

        managerPage.refreshAll();
        PlaywrightAssertions.assertThat(managerPage.applicationCard(applicationId)).isVisible();
        PlaywrightAssertions.assertThat(managerPage.applicationStatus(applicationId)).hasText("SUBMITTED");

        managerPage.requestDocuments(applicationId, "Загрузите паспорт и ИНН");

        PlaywrightAssertions.assertThat(managerPage.applicationStatus(applicationId))
                .hasText("DOCUMENTS_REQUESTED");
        managerPage.statusMessage.assertContainsText("Заявка #" + applicationId + ": DOCUMENTS_REQUESTED");
    }

    @Test
    @DisplayName("Менеджер проходит всю заявку и сделку через UI до статуса COMPLETED")
    @Story("Полный цикл через кабинет менеджера")
    @Severity(SeverityLevel.BLOCKER)
    void processApplicationAndDealThroughUi() {
        String address = "г. Москва, ул. Полный-UI, д. " + (System.nanoTime() % 1000);
        int applicationId = QaForgeWorkflow.createApplicationWithDocuments(api, "APARTMENT", address,
                new BigDecimal("6000000"));

        managerPage.refreshAll();
        PlaywrightAssertions.assertThat(managerPage.applicationCard(applicationId)).isVisible();

        managerPage.approvePreliminary(applicationId, "6000000", "Предварительно одобрено");
        PlaywrightAssertions.assertThat(managerPage.applicationStatus(applicationId))
                .hasText("PRELIMINARY_APPROVED");

        managerPage.checkParticipants(applicationId);
        PlaywrightAssertions.assertThat(managerPage.applicationStatus(applicationId))
                .hasText("PARTICIPANTS_CHECKED");

        managerPage.legalCheck(applicationId);
        PlaywrightAssertions.assertThat(managerPage.applicationStatus(applicationId))
                .hasText("LEGAL_CHECKED");

        managerPage.approveFinal(applicationId, "5800000", "Финально одобрено");
        PlaywrightAssertions.assertThat(managerPage.applicationStatus(applicationId))
                .hasText("FINAL_APPROVED");

        String cadastral = "77:01:" + (System.nanoTime() % 1_000_000);
        managerPage.createDeal(applicationId, "1", cadastral, "5800000", "Сделка создана");
        PlaywrightAssertions.assertThat(managerPage.applicationStatus(applicationId))
                .hasText("DEAL_CREATED");

        long dealId = findDealByApplication(applicationId);
        PlaywrightAssertions.assertThat(managerPage.dealCard(dealId)).isVisible();
        PlaywrightAssertions.assertThat(managerPage.dealStatus(dealId)).hasText("SELLER_INVITED");

        api.acceptDeal(dealId).assertStatus(200);
        managerPage.refreshAll();
        PlaywrightAssertions.assertThat(managerPage.dealStatus(dealId)).hasText("SELLER_ACCEPTED");

        managerPage.executeDeal(dealId);
        PlaywrightAssertions.assertThat(managerPage.dealStatus(dealId)).hasText("DEAL_EXECUTED");

        managerPage.fundsToBuyer(dealId);
        PlaywrightAssertions.assertThat(managerPage.dealStatus(dealId)).hasText("FUNDS_SENT_TO_BUYER");

        managerPage.registerRight(dealId);
        PlaywrightAssertions.assertThat(managerPage.dealStatus(dealId)).hasText("RIGHT_REGISTERED");

        managerPage.fundsToSeller(dealId);
        PlaywrightAssertions.assertThat(managerPage.dealStatus(dealId)).hasText("COMPLETED");
        PlaywrightAssertions.assertThat(managerPage.applicationStatus(applicationId)).hasText("COMPLETED");
    }

    @Test
    @DisplayName("Менеджер открывает документы заявки и скачивает документы покупателя и продавца")
    @Story("Документы заявки")
    @Severity(SeverityLevel.BLOCKER)
    void managerShowsAndDownloadsDocuments() {
        String address = "г. Москва, ул. Документы-UI, д. " + (System.nanoTime() % 1000);
        int applicationId = QaForgeWorkflow.createFinalApprovedApplication(api, "APARTMENT", address,
                new BigDecimal("5000000"));
        long dealId = QaForgeWorkflow.createDealForApplication(api, applicationId,
                new BigDecimal("5000000"));
        api.uploadSellerDocument(dealId, "DKP", "dkp.pdf", "seller-dkp-content")
                .assertStatus(200);

        managerPage.refreshAll();
        managerPage.showDocuments(applicationId);

        PlaywrightAssertions.assertThat(managerPage.buyerDocuments())
                .containsText("PASSPORT: passport.pdf");
        PlaywrightAssertions.assertThat(managerPage.sellerDocuments())
                .containsText("DKP: dkp.pdf");

        var documents = api.listManagerDocuments(applicationId).assertStatus(200);
        long buyerDocumentId = documents.jsonInt("buyerDocuments.0.id");
        long sellerDocumentId = documents.jsonInt("sellerDocuments.0.id");

        Download buyerDownload = page.waitForDownload(
                () -> managerPage.downloadBuyerDocument(applicationId, buyerDocumentId));
        assertEquals("passport.pdf", buyerDownload.suggestedFilename());
        managerPage.statusMessage.assertContainsText("Документ passport.pdf скачан");

        Download sellerDownload = page.waitForDownload(
                () -> managerPage.downloadSellerDocument(applicationId, sellerDocumentId));
        assertEquals("dkp.pdf", sellerDownload.suggestedFilename());
        managerPage.statusMessage.assertContainsText("Документ dkp.pdf скачан");
    }

    private long findDealByApplication(int applicationId) {
        JsonArray deals = api.listManagerDeals().assertStatus(200).jsonArray();
        for (JsonElement element : deals) {
            var deal = element.getAsJsonObject();
            if (deal.has("applicationId") && deal.get("applicationId").getAsInt() == applicationId) {
                return deal.get("id").getAsLong();
            }
        }
        throw new AssertionError("Сделка по заявке #" + applicationId + " не найдена");
    }
}
