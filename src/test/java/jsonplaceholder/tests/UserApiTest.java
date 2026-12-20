package jsonplaceholder.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import jsonplaceholder.base.BaseApiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Epic("JSONPlaceholder API")
@Feature("Users")
class UserApiTest extends BaseApiTest {

    @Test
    @DisplayName("GET /users возвращает 10 пользователей")
    @Story("Получение списка пользователей")
    @Severity(SeverityLevel.CRITICAL)
    void getUsers() {
        client.getUsers()
                .assertStatus(200)
                .assertHeaderContains("content-type", "application/json")
                .assertJsonArraySize(10)
                .assertJsonPath("0.id", 1)
                .assertJsonPath("0.username", "Bret");
    }

    @Test
    @DisplayName("GET /users/1 возвращает пользователя с вложенными address и company")
    @Story("Получение пользователя по id")
    @Severity(SeverityLevel.CRITICAL)
    void getUserById() {
        client.getUser(1)
                .assertStatus(200)
                .assertJsonPath("id", 1)
                .assertJsonPath("name", "Leanne Graham")
                .assertJsonPath("username", "Bret")
                .assertJsonStringNotEmpty("email")
                .assertJsonPath("address.city", "Gwenborough")
                .assertJsonPath("address.geo.lat", "-37.3159")
                .assertJsonPath("company.name", "Romaguera-Crona")
                .assertJsonStringNotEmpty("phone")
                .assertJsonStringNotEmpty("website");
    }

    @Test
    @DisplayName("GET /users?username=Bret возвращает одного пользователя")
    @Story("Фильтрация пользователей")
    @Severity(SeverityLevel.NORMAL)
    void getUsersByUsername() {
        client.getUsersByUsername("Bret")
                .assertStatus(200)
                .assertJsonArraySize(1)
                .assertJsonArrayAllFieldEqual("username", "Bret")
                .assertJsonPath("0.id", 1);
    }

    @Test
    @DisplayName("GET /users/1/posts возвращает 10 постов пользователя 1")
    @Story("Вложенные ресурсы")
    @Severity(SeverityLevel.NORMAL)
    void getUserPosts() {
        client.getUserPosts(1)
                .assertStatus(200)
                .assertJsonArraySize(10)
                .assertJsonArrayAllFieldEqual("userId", 1)
                .assertJsonPath("0.id", 1);
    }

    @Test
    @DisplayName("GET /users/{id} для несуществующего пользователя возвращает 404")
    @Story("Отрицательные сценарии")
    @Severity(SeverityLevel.NORMAL)
    void getUserNotFound() {
        client.getUser(999_999)
                .assertStatus(404);
    }
}
