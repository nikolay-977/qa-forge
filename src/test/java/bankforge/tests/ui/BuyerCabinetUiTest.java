package bankforge.tests.ui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import bankforge.pages.BuyerCabinetPage;
import bankforge.support.QaForgeWorkflow;
import ru.qaforge.core.PlaywrightPageFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

@Epic("QA Forge UI")
@Feature("Кабинет покупателя")
class BuyerCabinetUiTest extends BaseQaForgeUiTest {

    private BuyerCabinetPage buyerPage;

    @BeforeEach
    void precondition() {
        buyerPage = PlaywrightPageFactory.create(page, BuyerCabinetPage.class);
        buyerPage.open();
    }

    @Test
    @DisplayName("Покупатель подаёт заявку через форму, заявка появляется в списке и деталях")
    @Story("Подача заявки через UI")
    @Severity(SeverityLevel.BLOCKER)
    void createApplicationThroughForm() {
        String address = "г. Москва, ул. UI-тестовая, д. " + (System.nanoTime() % 1000);

        buyerPage.submitNewApplication("APARTMENT", address, "Квартира рядом с метро", "5000000", "20");

        buyerPage.statusMessage.assertContainsText("подана");
        buyerPage.applications.assertContainsText(address);
        buyerPage.applicationDetails.assertContainsText("APARTMENT");
        buyerPage.applicationDetails.assertContainsText(address);

        int applicationId = findApplicationByAddress(address);
        PlaywrightAssertions.assertThat(buyerPage.applicationStatus(applicationId)).hasText("SUBMITTED");
        PlaywrightAssertions.assertThat(buyerPage.detailStatus()).hasText("SUBMITTED");
    }

    @Test
    @DisplayName("Покупатель загружает документ PASSPORT, статус заявки меняется на DOCUMENTS_UPLOADED")
    @Story("Загрузка документа через UI")
    @Severity(SeverityLevel.CRITICAL)
    void uploadDocumentThroughUi(@TempDir Path tempDir) throws IOException {
        String address = "г. Самара, ул. Файловая, д. " + (System.nanoTime() % 1000);
        int applicationId = QaForgeWorkflow.createApplication(api, "LAND", address, new BigDecimal("2800000"));
        api.requestDocuments(applicationId, QaForgeWorkflow.ALL_DOCUMENTS, "Загрузите пакет документов")
                .assertStatus(200);

        buyerPage.refreshApplications();
        buyerPage.applications.assertContainsText(address);
        buyerPage.openApplication(applicationId);
        PlaywrightAssertions.assertThat(buyerPage.detailStatus()).hasText("DOCUMENTS_REQUESTED");
        PlaywrightAssertions.assertThat(buyerPage.requiredDocuments())
                .containsText("PASSPORT, INN, INCOME, EGRN, DKP");

        Path file = tempDir.resolve("passport.txt");
        Files.writeString(file, "Паспорт покупателя");
        buyerPage.uploadDocument("PASSPORT", file);

        buyerPage.statusMessage.assertContainsText("Документ PASSPORT загружен");
        PlaywrightAssertions.assertThat(buyerPage.detailStatus()).hasText("DOCUMENTS_UPLOADED");
        PlaywrightAssertions.assertThat(buyerPage.uploadedDocuments())
                .containsText("PASSPORT: passport.txt");
    }

    @Test
    @DisplayName("Покупатель видит запрошенные менеджером документы и комментарий")
    @Story("Требования к документам")
    @Severity(SeverityLevel.NORMAL)
    void requiredDocumentsShown() {
        String address = "г. Казань, ул. Требовательная, д. " + (System.nanoTime() % 1000);
        int applicationId = QaForgeWorkflow.createApplication(api, "HOUSE_CONSTRUCTION", address,
                new BigDecimal("6500000"));
        api.requestDocuments(applicationId, QaForgeWorkflow.ALL_DOCUMENTS, "Загрузите полный пакет")
                .assertStatus(200);

        buyerPage.refreshApplications();
        buyerPage.applications.assertContainsText(address);
        buyerPage.openApplication(applicationId);

        PlaywrightAssertions.assertThat(buyerPage.requiredDocuments())
                .containsText("PASSPORT, INN, INCOME, EGRN, DKP");
        buyerPage.applicationDetails.assertContainsText("Комментарий менеджера: Загрузите полный пакет");
    }

    @Test
    @DisplayName("Загрузка документа без выбора файла показывает ошибку")
    @Story("Валидация формы загрузки")
    @Severity(SeverityLevel.NORMAL)
    void uploadWithoutFileShowsError() {
        String address = "г. Пермь, ул. Безфайловая, д. " + (System.nanoTime() % 1000);
        int applicationId = QaForgeWorkflow.createApplication(api, "APARTMENT", address,
                new BigDecimal("3100000"));

        buyerPage.refreshApplications();
        buyerPage.applications.assertContainsText(address);
        buyerPage.openApplication(applicationId);
        buyerPage.uploadDocumentButton.clickButton();

        buyerPage.statusMessage.assertContainsText("Выберите файл документа");
    }

    private int findApplicationByAddress(String address) {
        JsonArray applications = api.listBuyerApplications().assertStatus(200).jsonArray();
        for (JsonElement element : applications) {
            JsonObject application = element.getAsJsonObject();
            if (application.has("propertyAddress")
                    && address.equals(application.get("propertyAddress").getAsString())) {
                return application.get("id").getAsInt();
            }
        }
        throw new AssertionError("Заявка с адресом '" + address + "' не найдена в списке покупателя");
    }
}
