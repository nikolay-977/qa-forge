package jsonplaceholder.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import jsonplaceholder.base.BaseApiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Epic("JSONPlaceholder API")
@Feature("Todos")
class TodoApiTest extends BaseApiTest {

    @Test
    @DisplayName("GET /todos возвращает список задач")
    @Story("Получение списка задач")
    @Severity(SeverityLevel.CRITICAL)
    void getTodos() {
        client.getTodos()
                .assertStatus(200)
                .assertHeaderContains("content-type", "application/json")
                .assertJsonArraySize(200)
                .assertJsonPath("0.id", 1)
                .assertJsonPath("0.userId", 1);
    }

    @ParameterizedTest(name = "completed={0} — задач {1}")
    @CsvSource({
            "false, 110",
            "true, 90"
    })
    @DisplayName("GET /todos?completed=... фильтрует задачи по статусу")
    @Story("Фильтрация задач")
    @Severity(SeverityLevel.NORMAL)
    void getTodosByCompleted(boolean completed, int expectedSize) {
        client.getTodosByCompleted(completed)
                .assertStatus(200)
                .assertJsonArraySize(expectedSize)
                .assertJsonArrayAllFieldEqual("completed", completed);
    }

    @Test
    @DisplayName("GET /todos/1 возвращает задачу пользователя 1")
    @Story("Получение задачи по id")
    @Severity(SeverityLevel.CRITICAL)
    void getTodoById() {
        client.getTodo(1)
                .assertStatus(200)
                .assertJsonPath("id", 1)
                .assertJsonPath("userId", 1)
                .assertJsonPath("completed", false)
                .assertJsonStringNotEmpty("title");
    }

    @Test
    @DisplayName("GET /users/1/todos возвращает 20 задач пользователя 1")
    @Story("Вложенные ресурсы")
    @Severity(SeverityLevel.NORMAL)
    void getUserTodos() {
        client.getUserTodos(1)
                .assertStatus(200)
                .assertJsonArraySize(20)
                .assertJsonArrayAllFieldEqual("userId", 1);
    }

    @Test
    @DisplayName("GET /todos/{id} для несуществующей задачи возвращает 404")
    @Story("Отрицательные сценарии")
    @Severity(SeverityLevel.NORMAL)
    void getTodoNotFound() {
        client.getTodo(999_999)
                .assertStatus(404);
    }
}
