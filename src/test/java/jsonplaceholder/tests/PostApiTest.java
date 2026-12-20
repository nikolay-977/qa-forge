package jsonplaceholder.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import jsonplaceholder.base.BaseApiTest;
import jsonplaceholder.models.Post;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

@Epic("JSONPlaceholder API")
@Feature("Posts")
class PostApiTest extends BaseApiTest {

    @Test
    @DisplayName("GET /posts возвращает 100 постов")
    @Story("Получение списка постов")
    @Severity(SeverityLevel.CRITICAL)
    void getPosts() {
        client.getPosts()
                .assertStatus(200)
                .assertHeaderContains("content-type", "application/json")
                .assertJsonArraySize(100)
                .assertJsonPath("0.id", 1)
                .assertJsonStringNotEmpty("0.title")
                .assertJsonStringNotEmpty("0.body");
    }

    @Test
    @DisplayName("GET /posts/1 возвращает пост с ожидаемыми полями")
    @Story("Получение поста по id")
    @Severity(SeverityLevel.CRITICAL)
    void getPostById() {
        client.getPost(1)
                .assertStatus(200)
                .assertHeaderContains("content-type", "application/json")
                .assertJsonPath("id", 1)
                .assertJsonPath("userId", 1)
                .assertJsonStringNotEmpty("title")
                .assertJsonStringNotEmpty("body");
    }

    @Test
    @DisplayName("GET /posts/{id} для несуществующего поста возвращает 404")
    @Story("Отрицательные сценарии")
    @Severity(SeverityLevel.NORMAL)
    void getPostNotFound() {
        client.getPost(999_999)
                .assertStatus(404);
    }

    @Test
    @DisplayName("GET /posts?userId=1 возвращает 10 постов пользователя 1")
    @Story("Фильтрация постов")
    @Severity(SeverityLevel.NORMAL)
    void getPostsByUser() {
        client.getPostsByUser(1)
                .assertStatus(200)
                .assertJsonArraySize(10)
                .assertJsonArrayAllFieldEqual("userId", 1);
    }

    @Test
    @DisplayName("GET /posts/1/comments возвращает 5 комментариев поста")
    @Story("Вложенные ресурсы")
    @Severity(SeverityLevel.NORMAL)
    void getPostComments() {
        client.getPostComments(1)
                .assertStatus(200)
                .assertHeaderContains("content-type", "application/json")
                .assertJsonArraySize(5)
                .assertJsonArrayAllFieldEqual("postId", 1)
                .assertJsonStringNotEmpty("0.email");
    }

    @Test
    @DisplayName("POST /posts создаёт пост и возвращает 201 с Location")
    @Story("Создание поста")
    @Severity(SeverityLevel.BLOCKER)
    void createPost() {
        Post post = Post.builder()
                .userId(1)
                .title("Новый пост")
                .body("Текст нового поста")
                .build();

        client.createPost(post)
                .assertStatus(201)
                .assertHeaderContains("content-type", "application/json")
                .assertHeaderContains("location", "/posts/101")
                .assertJsonPath("id", 101)
                .assertJsonPath("userId", post.userId())
                .assertJsonPath("title", post.title())
                .assertJsonPath("body", post.body());
    }

    @Test
    @DisplayName("PUT /posts/1 полностью обновляет пост")
    @Story("Обновление поста")
    @Severity(SeverityLevel.CRITICAL)
    void updatePost() {
        Post updated = Post.builder()
                .id(1)
                .userId(1)
                .title("Обновлённый заголовок")
                .body("Обновлённый текст")
                .build();

        client.updatePost(1, updated)
                .assertStatus(200)
                .assertJsonPath("id", 1)
                .assertJsonPath("userId", updated.userId())
                .assertJsonPath("title", updated.title())
                .assertJsonPath("body", updated.body());
    }

    @Test
    @DisplayName("PATCH /posts/1 частично обновляет заголовок")
    @Story("Частичное обновление поста")
    @Severity(SeverityLevel.NORMAL)
    void patchPost() {
        client.patchPost(1, Map.of("title", "Частично обновлённый заголовок"))
                .assertStatus(200)
                .assertJsonPath("id", 1)
                .assertJsonPath("userId", 1)
                .assertJsonPath("title", "Частично обновлённый заголовок")
                .assertJsonStringNotEmpty("body");
    }

    @Test
    @DisplayName("DELETE /posts/1 удаляет пост и возвращает пустой JSON")
    @Story("Удаление поста")
    @Severity(SeverityLevel.CRITICAL)
    void deletePost() {
        client.deletePost(1)
                .assertStatus(200)
                .assertHeaderContains("content-type", "application/json")
                .assertBodyContains("{}");
    }
}
