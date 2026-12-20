package ru.qaforge.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class ApiResponse {

    private static final Logger log = LoggerFactory.getLogger(ApiResponse.class);
    private static final int BODY_PREVIEW_LIMIT = 12000;

    private final String requestMethod;
    private final String requestPath;
    private final String url;
    private final int status;
    private final String statusText;
    private final Map<String, String> headers;
    private final String body;

    ApiResponse(String requestMethod, String requestPath, String url, int status,
                String statusText, Map<String, String> headers, String body) {
        this.requestMethod = requestMethod;
        this.requestPath = requestPath;
        this.url = url;
        this.status = status;
        this.statusText = statusText;
        Map<String, String> normalized = new LinkedHashMap<>();
        if (headers != null) {
            headers.forEach((name, value) -> normalized.put(name.toLowerCase(), value));
        }
        this.headers = Collections.unmodifiableMap(normalized);
        this.body = body == null ? "" : body;
    }

    public int status() {
        return status;
    }

    public String statusText() {
        return statusText;
    }

    public String body() {
        return body;
    }

    public String url() {
        return url;
    }

    public Map<String, String> headers() {
        return headers;
    }

    public String header(String name) {
        return headers.get(name.toLowerCase());
    }

    @Step("Проверяю статус ответа = {0}")
    public ApiResponse assertStatus(int expectedStatus) {
        log.debug("Проверяю статус ответа: ожидался {}, получен {}", expectedStatus, status);
        if (status != expectedStatus) {
            throw new AssertionError(
                    "Ожидался статус " + expectedStatus + ", но получен " + status
                            + " (" + statusText + ") для " + requestMethod + " " + requestPath
                            + "\nТело ответа: " + preview());
        }
        return this;
    }

    @Step("Проверяю, что статус ответа успешный (2xx)")
    public ApiResponse assertSuccessStatus() {
        if (status < 200 || status >= 300) {
            throw new AssertionError(
                    "Ожидался успешный статус 2xx, но получен " + status + " (" + statusText
                            + ") для " + requestMethod + " " + requestPath
                            + "\nТело ответа: " + preview());
        }
        return this;
    }

    @Step("Проверяю заголовок ответа '{0}' содержит '{1}'")
    public ApiResponse assertHeaderContains(String name, String expectedPart) {
        String actual = header(name);
        if (actual == null || !actual.contains(expectedPart)) {
            throw new AssertionError(
                    "Ожидалось, что заголовок '" + name + "' содержит '" + expectedPart
                            + "', но получено '" + actual + "'");
        }
        return this;
    }

    @Step("Проверяю, что тело ответа содержит '{0}'")
    public ApiResponse assertBodyContains(String expectedPart) {
        log.debug("Проверяю, что тело ответа содержит '{}'", expectedPart);
        if (!body.contains(expectedPart)) {
            throw new AssertionError(
                    "Ожидалось, что тело ответа содержит '" + expectedPart
                            + "', но получено: " + preview());
        }
        return this;
    }

    @Step("Проверяю, что JSON-путь '{0}' существует")
    public ApiResponse assertJsonPathExists(String path) {
        resolveJsonPath(path);
        return this;
    }

    @Step("Проверяю, что JSON-путь '{0}' равен '{1}'")
    public ApiResponse assertJsonPath(String path, Object expected) {
        log.debug("Проверяю JSON-путь '{}' = '{}'", path, expected);
        JsonElement actual = resolveJsonPath(path);
        JsonElement expectedElement = ApiClient.GSON.toJsonTree(expected);
        if (!Objects.equals(actual, expectedElement)) {
            throw new AssertionError(
                    "Ожидалось значение '" + expectedElement + "' по пути '" + path
                            + "', но получено '" + actual + "'\nТело ответа: " + preview());
        }
        return this;
    }

    @Step("Проверяю, что JSON-строка по пути '{0}' не пустая")
    public ApiResponse assertJsonStringNotEmpty(String path) {
        JsonElement element = resolveJsonPath(path);
        if (!element.isJsonPrimitive() || element.getAsString().isBlank()) {
            throw new AssertionError(
                    "Ожидалась непустая строка по пути '" + path
                            + "', но получено '" + element + "'");
        }
        return this;
    }

    @Step("Проверяю, что JSON-число по пути '{0}' больше {1}")
    public ApiResponse assertJsonIntGreaterThan(String path, int boundary) {
        JsonElement element = resolveJsonPath(path);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()
                || element.getAsInt() <= boundary) {
            throw new AssertionError(
                    "Ожидалось число больше " + boundary + " по пути '" + path
                            + "', но получено '" + element + "'");
        }
        return this;
    }

    @Step("Проверяю, что JSON-массив не пустой")
    public ApiResponse assertJsonArrayNotEmpty() {
        return assertJsonArrayNotEmpty("");
    }

    @Step("Проверяю, что JSON-массив по пути '{0}' не пустой")
    public ApiResponse assertJsonArrayNotEmpty(String path) {
        JsonArray array = jsonArray(path);
        if (array.isEmpty()) {
            throw new AssertionError("Ожидался непустой JSON-массив по пути '" + path
                    + "', но получено: " + preview());
        }
        return this;
    }

    @Step("Проверяю размер JSON-массива = {0}")
    public ApiResponse assertJsonArraySize(int expectedSize) {
        return assertJsonArraySize("", expectedSize);
    }

    @Step("Проверяю размер JSON-массива по пути '{0}' = {1}")
    public ApiResponse assertJsonArraySize(String path, int expectedSize) {
        JsonArray array = jsonArray(path);
        if (array.size() != expectedSize) {
            throw new AssertionError("Ожидался JSON-массив размером " + expectedSize
                    + " по пути '" + path + "', но получено " + array.size()
                    + "\nТело ответа: " + preview());
        }
        return this;
    }

    @Step("Проверяю, что все элементы JSON-массива имеют поле '{0}' = '{1}'")
    public ApiResponse assertJsonArrayAllFieldEqual(String field, Object expected) {
        JsonArray array = jsonArray();
        if (array.isEmpty()) {
            throw new AssertionError("Ожидался непустой JSON-массив для проверки поля '" + field + "'");
        }
        JsonElement expectedElement = ApiClient.GSON.toJsonTree(expected);
        for (JsonElement element : array) {
            if (!element.isJsonObject()) {
                throw new AssertionError("Элемент JSON-массива не является объектом: " + element);
            }
            JsonObject object = element.getAsJsonObject();
            if (!object.has(field) || !Objects.equals(object.get(field), expectedElement)) {
                throw new AssertionError(
                        "Ожидалось, что все элементы JSON-массива имеют '" + field
                                + "' = '" + expected + "', но найден элемент: " + object);
            }
        }
        return this;
    }

    @Step("Проверяю, что JSON-массив содержит объект с '{0}' = '{1}'")
    public ApiResponse assertJsonArrayFieldContains(String field, Object expected) {
        return assertJsonArrayFieldContains("", field, expected);
    }

    @Step("Проверяю, что JSON-массив по пути '{0}' содержит объект с '{1}' = '{2}'")
    public ApiResponse assertJsonArrayFieldContains(String path, String field, Object expected) {
        JsonArray array = jsonArray(path);
        JsonElement expectedElement = ApiClient.GSON.toJsonTree(expected);
        for (JsonElement element : array) {
            if (element.isJsonObject()) {
                JsonObject object = element.getAsJsonObject();
                if (object.has(field) && Objects.equals(object.get(field), expectedElement)) {
                    return this;
                }
            }
        }
        throw new AssertionError(
                "В JSON-массиве по пути '" + path + "' не найден объект с '" + field
                        + "' = '" + expected + "'\nТело ответа: " + preview());
    }

    public JsonElement json() {
        try {
            return JsonParser.parseString(body);
        } catch (Exception e) {
            throw new AssertionError("Ответ не является корректным JSON: " + preview(), e);
        }
    }

    public JsonArray jsonArray() {
        return jsonArray("");
    }

    public JsonArray jsonArray(String path) {
        JsonElement element = resolveJsonPath(path);
        if (!element.isJsonArray()) {
            throw new AssertionError("Ожидался JSON-массив по пути '" + path
                    + "', но получено: " + element);
        }
        return element.getAsJsonArray();
    }

    public String jsonString(String path) {
        JsonElement element = resolveJsonPath(path);
        if (element == null || element.isJsonNull()) {
            throw new AssertionError("По пути '" + path + "' нет строкового значения: " + preview());
        }
        return element.getAsString();
    }

    public int jsonInt(String path) {
        JsonElement element = resolveJsonPath(path);
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            throw new AssertionError("По пути '" + path + "' нет числового значения: " + preview());
        }
        return element.getAsInt();
    }

    public boolean jsonBoolean(String path) {
        JsonElement element = resolveJsonPath(path);
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isBoolean()) {
            throw new AssertionError("По пути '" + path + "' нет логического значения: " + preview());
        }
        return element.getAsBoolean();
    }

    public <T> T as(Class<T> type) {
        return ApiClient.GSON.fromJson(body, type);
    }

    private JsonElement resolveJsonPath(String path) {
        JsonElement current = json();
        if (path == null || path.isBlank()) {
            return current;
        }
        for (String rawPart : path.split("\\.")) {
            String part = rawPart.replace("[", "").replace("]", "");
            if (current.isJsonObject()) {
                JsonObject object = current.getAsJsonObject();
                if (!object.has(part)) {
                    throw new AssertionError("В JSON-ответе отсутствует поле '" + path
                            + "' (не найден сегмент '" + part + "')\nТело ответа: " + preview());
                }
                current = object.get(part);
            } else if (current.isJsonArray()) {
                JsonArray array = current.getAsJsonArray();
                int index;
                try {
                    index = Integer.parseInt(part);
                } catch (NumberFormatException e) {
                    throw new AssertionError("Ожидался индекс массива в пути '" + path
                            + "', но получено '" + part + "'", e);
                }
                if (index < 0 || index >= array.size()) {
                    throw new AssertionError("Индекс " + index + " вне диапазона массива (размер "
                            + array.size() + ") в пути '" + path + "'");
                }
                current = array.get(index);
            } else {
                throw new AssertionError("Невозможно пройти путь '" + path
                        + "' через значение: " + current);
            }
        }
        return current;
    }

    String describe() {
        StringBuilder description = new StringBuilder();
        description.append("Status: ").append(status).append(' ').append(statusText).append('\n');
        description.append("URL: ").append(url).append('\n');
        if (!body.isBlank()) {
            description.append("Body:\n")
                    .append(ApiClient.maskSecrets(ApiClient.prettyJson(body))).append('\n');
        }
        return description.toString();
    }

    private String preview() {
        String masked = ApiClient.maskSecrets(body);
        if (masked.length() <= BODY_PREVIEW_LIMIT) {
            return masked;
        }
        return masked.substring(0, BODY_PREVIEW_LIMIT) + "... (truncated)";
    }
}
