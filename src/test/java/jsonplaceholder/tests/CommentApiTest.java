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
@Feature("Comments")
class CommentApiTest extends BaseApiTest {

    @Test
    @DisplayName("GET /comments/1 возвращает комментарий с полями")
    @Story("Получение комментария по id")
    @Severity(SeverityLevel.CRITICAL)
    void getCommentById() {
        client.getComment(1)
                .assertStatus(200)
                .assertHeaderContains("content-type", "application/json")
                .assertJsonPath("id", 1)
                .assertJsonPath("postId", 1)
                .assertJsonStringNotEmpty("name")
                .assertJsonStringNotEmpty("email")
                .assertJsonStringNotEmpty("body");
    }

    @Test
    @DisplayName("GET /comments?postId=1 возвращает комментарии только поста 1")
    @Story("Фильтрация комментариев")
    @Severity(SeverityLevel.NORMAL)
    void getCommentsByPost() {
        client.getCommentsByPost(1)
                .assertStatus(200)
                .assertJsonArraySize(5)
                .assertJsonArrayAllFieldEqual("postId", 1);
    }

    @Test
    @DisplayName("GET /comments/{id} для несуществующего комментария возвращает 404")
    @Story("Отрицательные сценарии")
    @Severity(SeverityLevel.NORMAL)
    void getCommentNotFound() {
        client.getComment(999_999)
                .assertStatus(404);
    }
}
