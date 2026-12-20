package restfulbooker.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import restfulbooker.base.BaseApiTest;

@Epic("Restful Booker API")
@Feature("Health check")
class PingApiTest extends BaseApiTest {

    @Test
    @DisplayName("GET /ping возвращает 201 и подтверждает доступность сервиса")
    @Severity(SeverityLevel.CRITICAL)
    void ping() {
        client.ping()
                .assertStatus(201)
                .assertHeaderContains("content-type", "text/plain")
                .assertBodyContains("Created");
    }
}
