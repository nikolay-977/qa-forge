package bankforge.tests.api;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import bankforge.base.BaseQaForgeApiTest;
import bankforge.support.QaForgeWorkflow;
import ru.qaforge.api.ApiResponse;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("QA Forge API")
@Feature("Кабинет покупателя")
class BuyerApiTest extends BaseQaForgeApiTest {

    @ParameterizedTest(name = "Тип недвижимости: {0}")
    @ValueSource(strings = {"APARTMENT", "LAND", "HOUSE_CONSTRUCTION"})
    @DisplayName("Покупатель подаёт заявку по каждому типу недвижимости")
    @Story("Подача заявки")
    @Severity(SeverityLevel.BLOCKER)
    void createApplicationForEachPropertyType(String propertyType) {
        String address = "г. Москва, ул. Тестовая, д. " + System.nanoTime() % 1000;
        ApiResponse response = client.createApplication(propertyType, address, "Новая заявка",
                new BigDecimal("5000000"), 20);

        response.assertStatus(201)
                .assertJsonPath("status", "SUBMITTED")
                .assertJsonPath("buyerId", 1)
                .assertJsonPath("propertyType", propertyType)
                .assertJsonPath("propertyAddress", address)
                .assertJsonPath("requestedAmount", 5000000)
                .assertJsonPath("termYears", 20)
                .assertJsonArraySize("documents", 0)
                .assertJsonArraySize("documentRequirements", 0)
                .assertJsonArraySize("creditApprovals", 0)
                .assertJsonIntGreaterThan("id", 0);
    }

    @Test
    @DisplayName("Созданная заявка отображается в списке заявок покупателя")
    @Story("Список заявок")
    @Severity(SeverityLevel.CRITICAL)
    void createdApplicationAppearsInBuyerList() {
        int applicationId = QaForgeWorkflow.createApplication(client, "LAND",
                "Московская обл., уч. 7", new BigDecimal("3000000"));

        client.listBuyerApplications()
                .assertStatus(200)
                .assertJsonArrayFieldContains("id", applicationId);
    }

    @Test
    @DisplayName("GET заявки возвращает полную структуру с документами и согласованиями")
    @Story("Карточка заявки")
    @Severity(SeverityLevel.CRITICAL)
    void getApplicationReturnsFullStructure() {
        int applicationId = QaForgeWorkflow.createApplication(client, "HOUSE_CONSTRUCTION",
                "Ленинградская обл., ИЖС", new BigDecimal("8000000"));

        client.getApplication(applicationId)
                .assertStatus(200)
                .assertJsonPath("id", applicationId)
                .assertJsonPath("status", "SUBMITTED")
                .assertJsonPathExists("documents")
                .assertJsonPathExists("documentRequirements")
                .assertJsonPathExists("creditApprovals")
                .assertJsonPathExists("createdAt")
                .assertJsonPathExists("updatedAt");
    }

    @Test
    @DisplayName("Менеджер запрашивает документы, покупатель загружает весь пакет")
    @Story("Загрузка документов")
    @Severity(SeverityLevel.BLOCKER)
    void requestAndUploadAllDocuments() {
        int applicationId = QaForgeWorkflow.createApplication(client, "APARTMENT",
                "г. Казань, ул. Квартирная, д. 5", new BigDecimal("6000000"));

        client.requestDocuments(applicationId, QaForgeWorkflow.ALL_DOCUMENTS, "Нужен полный пакет")
                .assertStatus(200)
                .assertJsonPath("status", "DOCUMENTS_REQUESTED")
                .assertJsonPath("managerComment", "Нужен полный пакет")
                .assertJsonArraySize("documentRequirements", QaForgeWorkflow.ALL_DOCUMENTS.size());

        for (String docType : QaForgeWorkflow.ALL_DOCUMENTS) {
            client.uploadDocument(applicationId, docType, docType.toLowerCase() + ".pdf", "content-" + docType)
                    .assertStatus(200)
                    .assertJsonPath("status", "DOCUMENTS_UPLOADED");
        }

        client.listDocuments(applicationId)
                .assertStatus(200)
                .assertJsonArraySize(QaForgeWorkflow.ALL_DOCUMENTS.size())
                .assertJsonArrayAllFieldEqual("status", "UPLOADED");
    }

    @Test
    @DisplayName("Список документов заявки содержит загруженные типы и статус UPLOADED")
    @Story("Документы заявки")
    @Severity(SeverityLevel.NORMAL)
    void documentsListContainsUploadedDocument() {
        int applicationId = QaForgeWorkflow.createApplicationWithDocuments(client, "APARTMENT",
                "г. Самара, ул. Документная, д. 9", new BigDecimal("4000000"));

        client.listDocuments(applicationId)
                .assertStatus(200)
                .assertJsonArraySize(QaForgeWorkflow.ALL_DOCUMENTS.size())
                .assertJsonArrayAllFieldEqual("status", "UPLOADED")
                .assertJsonArrayFieldContains("docType", "EGRN");
    }

    @Test
    @DisplayName("Заявка с неподдерживаемым типом недвижимости отклоняется с 400")
    @Story("Валидация заявки")
    @Severity(SeverityLevel.NORMAL)
    void unsupportedPropertyTypeReturns400() {
        client.createApplication("GARAGE", "г. Москва, гараж 1", "Гараж",
                        new BigDecimal("1000000"), 10)
                .assertStatus(400)
                .assertBodyContains("Неподдерживаемый тип недвижимости");
    }

    @Test
    @DisplayName("Заявка без адреса отклоняется с 400")
    @Story("Валидация заявки")
    @Severity(SeverityLevel.NORMAL)
    void blankAddressReturns400() {
        client.createApplication("APARTMENT", "   ", "Без адреса",
                        new BigDecimal("1000000"), 10)
                .assertStatus(400)
                .assertBodyContains("propertyAddress");
    }

    @Test
    @DisplayName("Заявка с нулевой суммой отклоняется с 400")
    @Story("Валидация заявки")
    @Severity(SeverityLevel.NORMAL)
    void nonPositiveAmountReturns400() {
        client.createApplication("APARTMENT", "г. Москва, ул. Нулевая, д. 0", "Ноль",
                        BigDecimal.ZERO, 10)
                .assertStatus(400)
                .assertBodyContains("requestedAmount");
    }

    @Test
    @DisplayName("Заявка со сроком более 50 лет отклоняется с 400")
    @Story("Валидация заявки")
    @Severity(SeverityLevel.NORMAL)
    void tooLongTermReturns400() {
        client.createApplication("APARTMENT", "г. Москва, ул. Долгая, д. 50", "Слишком долго",
                        new BigDecimal("1000000"), 51)
                .assertStatus(400)
                .assertBodyContains("termYears");
    }

    @Test
    @DisplayName("Загрузка документа неподдерживаемого типа отклоняется с 400")
    @Story("Валидация документа")
    @Severity(SeverityLevel.NORMAL)
    void unsupportedDocumentTypeReturns400() {
        int applicationId = QaForgeWorkflow.createApplication(client, "APARTMENT",
                "г. Москва, ул. Файловая, д. 3", new BigDecimal("2000000"));

        client.uploadDocument(applicationId, "DRIVER_LICENSE", "license.pdf", "data")
                .assertStatus(400)
                .assertBodyContains("Неподдерживаемый тип документа");
    }

    @Test
    @DisplayName("Запрос несуществующей заявки возвращает 404")
    @Story("Обработка ошибок")
    @Severity(SeverityLevel.NORMAL)
    void unknownApplicationReturns404() {
        client.getApplication(999_999)
                .assertStatus(404)
                .assertBodyContains("Заявка не найдена");
    }

    @Test
    @DisplayName("Загрузка документа в несуществующую заявку возвращает 404")
    @Story("Обработка ошибок")
    @Severity(SeverityLevel.NORMAL)
    void uploadToUnknownApplicationReturns404() {
        ApiResponse response = client.uploadDocument(999_999, "PASSPORT", "passport.pdf", "data");
        response.assertStatus(404);
        assertTrue(response.body().contains("Заявка не найдена"));
    }
}
