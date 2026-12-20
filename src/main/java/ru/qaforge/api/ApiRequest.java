package ru.qaforge.api;

import io.qameta.allure.Param;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static io.qameta.allure.model.Parameter.Mode.MASKED;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ApiRequest {

    private static final Logger log = LoggerFactory.getLogger(ApiRequest.class);

    private final ApiRequestExecutor executor;
    private final String method;
    private final String path;
    private final Map<String, String> headers = new LinkedHashMap<>();
    private final Map<String, String> queryParams = new LinkedHashMap<>();
    private final Map<String, String> cookies = new LinkedHashMap<>();
    private final double timeoutMs;
    private String body;
    private boolean failOnStatusCode;

    ApiRequest(ApiClient client, String method, String path, double timeoutMs,
               Map<String, String> defaultHeaders) {
        this.executor = client::execute;
        this.method = method;
        this.path = path;
        this.timeoutMs = timeoutMs;
        this.headers.putAll(defaultHeaders);
    }

    @Step("Добавляю заголовок '{0}: {1}'")
    public ApiRequest header(String name, String value) {
        headers.put(name, value);
        return this;
    }

    @Step("Добавляю защищённый заголовок '{0}': ***")
    public ApiRequest headerMasked(String name, @Param(mode = MASKED) String value) {
        headers.put(name, value);
        return this;
    }

    @Step("Добавляю query-параметр '{0}={1}'")
    public ApiRequest query(String name, Object value) {
        queryParams.put(name, String.valueOf(value));
        return this;
    }

    @Step("Добавляю cookie '{0}'")
    public ApiRequest cookie(String name, @Param(mode = MASKED) String value) {
        cookies.put(name, value);
        return this;
    }

    @Step("Передаю JSON-тело запроса")
    public ApiRequest body(Object payload) {
        this.body = ApiClient.GSON.toJson(payload);
        headers.putIfAbsent("Content-Type", "application/json");
        return this;
    }

    @Step("Передаю JSON-тело запроса (секретные данные скрыты)")
    public ApiRequest bodyMasked(@Param(mode = MASKED) Object payload) {
        this.body = ApiClient.GSON.toJson(payload);
        headers.putIfAbsent("Content-Type", "application/json");
        return this;
    }

    @Step("Передаю JSON-тело запроса")
    public ApiRequest json(String rawJson) {
        this.body = rawJson;
        headers.putIfAbsent("Content-Type", "application/json");
        return this;
    }

    @Step("Разрешаю обработку любого HTTP-статуса")
    public ApiRequest allowAnyStatus() {
        this.failOnStatusCode = false;
        return this;
    }

    @Step("Включаю падение при ошибочном HTTP-статусе")
    public ApiRequest failOnStatusCode() {
        this.failOnStatusCode = true;
        return this;
    }

    @Step("Отправляю запрос {this.method} {this.path}")
    public ApiResponse send() {
        log.debug("Отправляю API-запрос {} {}", method, path);
        return executor.execute(this);
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    Map<String, String> getHeaders() {
        return Collections.unmodifiableMap(headers);
    }

    Map<String, String> getQueryParams() {
        return Collections.unmodifiableMap(queryParams);
    }

    Map<String, String> getCookies() {
        return Collections.unmodifiableMap(cookies);
    }

    String getBody() {
        return body;
    }

    double getTimeoutMs() {
        return timeoutMs;
    }

    boolean isFailOnStatusCode() {
        return failOnStatusCode;
    }

    String cookieHeader() {
        return String.join("; ", cookies.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .toList());
    }

    String describe(String baseUrl) {
        StringBuilder description = new StringBuilder();
        description.append(method).append(' ')
                .append(ApiClient.urlWithQuery(baseUrl, path, queryParams)).append('\n');
        description.append("Headers:\n");
        headers.forEach((name, value) -> description.append(name).append(": ")
                .append(ApiClient.isSensitiveHeader(name) ? "***" : value).append('\n'));
        if (!cookies.isEmpty()) {
            description.append("Cookie: ***").append('\n');
        }
        if (body != null) {
            description.append("Body:\n")
                    .append(ApiClient.maskSecrets(ApiClient.prettyJson(body))).append('\n');
        }
        return description.toString();
    }

    @FunctionalInterface
    interface ApiRequestExecutor {
        ApiResponse execute(ApiRequest request);
    }
}
