package restfulbooker.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import restfulbooker.base.BaseApiTest;

@Epic("Restful Booker API")
@Feature("Authentication")
class AuthApiTest extends BaseApiTest {

    @Test
    @DisplayName("POST /auth с валидными данными возвращает токен")
    @Story("Успешная авторизация")
    @Severity(SeverityLevel.BLOCKER)
    void authenticateWithValidCredentials() {
        client.authenticate(config.restfulBookerUsername(), config.restfulBookerPassword())
                .assertStatus(200)
                .assertHeaderContains("content-type", "application/json")
                .assertJsonPathExists("token")
                .assertJsonStringNotEmpty("token");
    }

    @Test
    @DisplayName("POST /auth с неверными данными возвращает Bad credentials")
    @Story("Неуспешная авторизация")
    @Severity(SeverityLevel.NORMAL)
    void authenticateWithInvalidCredentials() {
        client.authenticate(config.restfulBookerInvalidUsername(), config.restfulBookerInvalidPassword())
                .assertStatus(200)
                .assertJsonPath("reason", "Bad credentials");
    }

    @Test
    @DisplayName("Клиент сохраняет токен после авторизации")
    @Story("Успешная авторизация")
    @Severity(SeverityLevel.CRITICAL)
    void clientStoresToken() {
        client.authenticate()
                .assertAuthenticated();
    }
}
