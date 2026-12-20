package bankforge.tests.api;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import bankforge.base.BaseQaForgeApiTest;

@Epic("QA Forge API")
@Feature("Здоровье сервисов и профили кабинетов")
class HealthAndCabinetsApiTest extends BaseQaForgeApiTest {

    @Test
    @DisplayName("GET /api/health возвращает статус UP")
    @Story("Health-check приложения")
    @Severity(SeverityLevel.BLOCKER)
    void healthIsUp() {
        client.health()
                .assertStatus(200)
                .assertJsonPath("status", "UP")
                .assertJsonPath("service", "qa-forge");
    }

    @Test
    @DisplayName("GET /api/scoring/health возвращает статус UP")
    @Story("Health-check скоринг-сервиса")
    @Severity(SeverityLevel.CRITICAL)
    void scoringHealthIsUp() {
        client.scoringHealth()
                .assertStatus(200)
                .assertJsonPath("status", "UP")
                .assertJsonPath("service", "qa-forge-scoring");
    }

    @Test
    @DisplayName("GET /api/buyer/buyers/{id} возвращает профиль покупателя")
    @Story("Профиль покупателя")
    @Severity(SeverityLevel.CRITICAL)
    void buyerProfile() {
        client.getBuyer(1)
                .assertStatus(200)
                .assertJsonPath("id", 1)
                .assertJsonStringNotEmpty("fullName");
    }

    @Test
    @DisplayName("GET /api/seller/sellers/{id} возвращает профиль продавца")
    @Story("Профиль продавца")
    @Severity(SeverityLevel.CRITICAL)
    void sellerProfile() {
        client.getSeller(1)
                .assertStatus(200)
                .assertJsonPath("id", 1)
                .assertJsonStringNotEmpty("fullName");
    }

    @Test
    @DisplayName("GET /api/manager/managers/{id} возвращает профиль менеджера")
    @Story("Профиль менеджера")
    @Severity(SeverityLevel.CRITICAL)
    void managerProfile() {
        client.getManager(1)
                .assertStatus(200)
                .assertJsonPath("id", 1)
                .assertJsonStringNotEmpty("fullName");
    }

    @Test
    @DisplayName("Несуществующий покупатель возвращает 404 с описанием ошибки")
    @Story("Обработка ошибок")
    @Severity(SeverityLevel.NORMAL)
    void unknownBuyerReturns404() {
        client.getBuyer(999_999)
                .assertStatus(404)
                .assertJsonStringNotEmpty("error");
    }

    @Test
    @DisplayName("Несуществующий продавец возвращает 404")
    @Story("Обработка ошибок")
    @Severity(SeverityLevel.NORMAL)
    void unknownSellerReturns404() {
        client.getSeller(999_999)
                .assertStatus(404)
                .assertJsonStringNotEmpty("error");
    }

    @Test
    @DisplayName("Несуществующий менеджер возвращает 404")
    @Story("Обработка ошибок")
    @Severity(SeverityLevel.NORMAL)
    void unknownManagerReturns404() {
        client.getManager(999_999)
                .assertStatus(404)
                .assertJsonStringNotEmpty("error");
    }
}
