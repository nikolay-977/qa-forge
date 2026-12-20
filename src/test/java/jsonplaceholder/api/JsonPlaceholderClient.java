package jsonplaceholder.api;

import com.microsoft.playwright.Playwright;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jsonplaceholder.models.Post;
import ru.playwright.factory.config.TestConfig;
import ru.playwright.factory.config.TestConfigProvider;
import ru.playwright.factory.api.ApiClient;
import ru.playwright.factory.api.ApiResponse;

import java.util.Map;

public final class JsonPlaceholderClient implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(JsonPlaceholderClient.class);

    private final TestConfig config = TestConfigProvider.get();
    private final ApiClient api;

    public JsonPlaceholderClient(Playwright playwright) {
        log.info("Создаю API-клиент JSONPlaceholder: {}", config.jsonPlaceholderUrl());
        this.api = ApiClient.create(playwright, config.jsonPlaceholderUrl(),
                config.apiTimeoutMs(), config.apiMaxAttempts());
    }

    @Step("Получаю список постов")
    public ApiResponse getPosts() {
        log.info("GET /posts");
        return api.get("/posts").send();
    }

    @Step("Получаю посты пользователя id={0}")
    public ApiResponse getPostsByUser(int userId) {
        log.info("GET /posts?userId={}", userId);
        return api.get("/posts").query("userId", userId).send();
    }

    @Step("Получаю пост по id={0}")
    public ApiResponse getPost(int postId) {
        log.info("GET /posts/{}", postId);
        return api.get("/posts/" + postId).send();
    }

    @Step("Получаю комментарии поста id={0} через вложенный ресурс")
    public ApiResponse getPostComments(int postId) {
        log.info("GET /posts/{}/comments", postId);
        return api.get("/posts/" + postId + "/comments").send();
    }

    @Step("Создаю пост {0}")
    public ApiResponse createPost(Post post) {
        log.info("POST /posts");
        return api.post("/posts").body(post).send();
    }

    @Step("Обновляю пост id={0} данными {1}")
    public ApiResponse updatePost(int postId, Post post) {
        log.info("PUT /posts/{}", postId);
        return api.put("/posts/" + postId).body(post).send();
    }

    @Step("Частично обновляю пост id={0} полями {1}")
    public ApiResponse patchPost(int postId, Map<String, ?> fields) {
        log.info("PATCH /posts/{}", postId);
        return api.patch("/posts/" + postId).body(fields).send();
    }

    @Step("Удаляю пост id={0}")
    public ApiResponse deletePost(int postId) {
        log.info("DELETE /posts/{}", postId);
        return api.delete("/posts/" + postId).send();
    }

    @Step("Получаю комментарии с фильтром postId={0}")
    public ApiResponse getCommentsByPost(int postId) {
        log.info("GET /comments?postId={}", postId);
        return api.get("/comments").query("postId", postId).send();
    }

    @Step("Получаю комментарий по id={0}")
    public ApiResponse getComment(int commentId) {
        log.info("GET /comments/{}", commentId);
        return api.get("/comments/" + commentId).send();
    }

    @Step("Получаю список альбомов")
    public ApiResponse getAlbums() {
        log.info("GET /albums");
        return api.get("/albums").send();
    }

    @Step("Получаю альбом по id={0}")
    public ApiResponse getAlbum(int albumId) {
        log.info("GET /albums/{}", albumId);
        return api.get("/albums/" + albumId).send();
    }

    @Step("Получаю фотографии альбома id={0}")
    public ApiResponse getAlbumPhotos(int albumId) {
        log.info("GET /albums/{}/photos", albumId);
        return api.get("/albums/" + albumId + "/photos").send();
    }

    @Step("Получаю альбомы пользователя id={0}")
    public ApiResponse getUserAlbums(int userId) {
        log.info("GET /users/{}/albums", userId);
        return api.get("/users/" + userId + "/albums").send();
    }

    @Step("Получаю фотографию по id={0}")
    public ApiResponse getPhoto(int photoId) {
        log.info("GET /photos/{}", photoId);
        return api.get("/photos/" + photoId).send();
    }

    @Step("Получаю список задач")
    public ApiResponse getTodos() {
        log.info("GET /todos");
        return api.get("/todos").send();
    }

    @Step("Получаю задачи по статусу completed={0}")
    public ApiResponse getTodosByCompleted(boolean completed) {
        log.info("GET /todos?completed={}", completed);
        return api.get("/todos").query("completed", completed).send();
    }

    @Step("Получаю задачу по id={0}")
    public ApiResponse getTodo(int todoId) {
        log.info("GET /todos/{}", todoId);
        return api.get("/todos/" + todoId).send();
    }

    @Step("Получаю задачи пользователя id={0}")
    public ApiResponse getUserTodos(int userId) {
        log.info("GET /users/{}/todos", userId);
        return api.get("/users/" + userId + "/todos").send();
    }

    @Step("Получаю список пользователей")
    public ApiResponse getUsers() {
        log.info("GET /users");
        return api.get("/users").send();
    }

    @Step("Получаю пользователя по id={0}")
    public ApiResponse getUser(int userId) {
        log.info("GET /users/{}", userId);
        return api.get("/users/" + userId).send();
    }

    @Step("Получаю пользователя по username={0}")
    public ApiResponse getUsersByUsername(String username) {
        log.info("GET /users?username={}", username);
        return api.get("/users").query("username", username).send();
    }

    @Step("Получаю посты пользователя id={0} через вложенный ресурс")
    public ApiResponse getUserPosts(int userId) {
        log.info("GET /users/{}/posts", userId);
        return api.get("/users/" + userId + "/posts").send();
    }

    public ApiClient api() {
        return api;
    }

    @Override
    @Step("Закрываю API-клиент JSONPlaceholder")
    public void close() {
        api.close();
    }
}
