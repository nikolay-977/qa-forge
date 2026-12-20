package ru.qaforge.api;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.RequestOptions;
import io.qameta.allure.Allure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Pattern;

public final class ApiClient implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(ApiClient.class);

    static final Gson GSON = new Gson();
    private static final Pattern SECRET_JSON_FIELD = Pattern.compile(
            "(\"(?:password|passwd|secret|token|accessToken|refreshToken|access_token|refresh_token|authorization)\"\\s*:\\s*)\"[^\"]*\"",
            Pattern.CASE_INSENSITIVE);
    private static final Gson PRETTY_GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final double DEFAULT_TIMEOUT_MS = 10000;
    private static final int DEFAULT_MAX_ATTEMPTS = 6;

    private final APIRequestContext context;
    private final String baseUrl;
    private final double timeoutMs;
    private final int maxAttempts;
    private final Map<String, String> defaultHeaders;
    private final List<ApiExchange> exchanges = new CopyOnWriteArrayList<>();

    private ApiClient(APIRequestContext context, String baseUrl, double timeoutMs,
                      int maxAttempts, Map<String, String> defaultHeaders) {
        this.context = context;
        this.baseUrl = baseUrl;
        this.timeoutMs = timeoutMs;
        this.maxAttempts = maxAttempts;
        this.defaultHeaders = defaultHeaders;
    }

    public static ApiClient create(Playwright playwright, String baseUrl) {
        return create(playwright, baseUrl, DEFAULT_TIMEOUT_MS, DEFAULT_MAX_ATTEMPTS);
    }

    public static ApiClient create(Playwright playwright, String baseUrl,
                                   double timeoutMs, int maxAttempts) {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Accept", "application/json");
        APIRequestContext context = playwright.request().newContext(
                new APIRequest.NewContextOptions()
                        .setBaseURL(baseUrl)
                        .setIgnoreHTTPSErrors(true)
                        .setTimeout(timeoutMs)
                        .setExtraHTTPHeaders(headers));
        log.debug("Создаю API-клиент для '{}' (timeout={}ms, attempts={})",
                baseUrl, timeoutMs, maxAttempts);
        return new ApiClient(context, baseUrl, timeoutMs, maxAttempts, headers);
    }

    public ApiRequest get(String path) {
        return request("GET", path);
    }

    public ApiRequest post(String path) {
        return request("POST", path);
    }

    public ApiRequest put(String path) {
        return request("PUT", path);
    }

    public ApiRequest patch(String path) {
        return request("PATCH", path);
    }

    public ApiRequest delete(String path) {
        return request("DELETE", path);
    }

    public ApiRequest request(String method, String path) {
        return new ApiRequest(this, method, path, timeoutMs, defaultHeaders);
    }

    ApiResponse execute(ApiRequest request) {
        String requestDescription = request.describe(baseUrl);
        log.debug("HTTP {} {} (baseUrl='{}')", request.getMethod(), request.getPath(), baseUrl);
        Allure.addAttachment("HTTP request", "text/plain", requestDescription);

        PlaywrightException lastError = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                APIResponse rawResponse = context.fetch(request.getPath(), buildOptions(request));
                try {
                    ApiResponse response = new ApiResponse(
                            request.getMethod(),
                            request.getPath(),
                            rawResponse.url(),
                            rawResponse.status(),
                            rawResponse.statusText(),
                            rawResponse.headers(),
                            rawResponse.text());
                    exchanges.add(new ApiExchange(requestDescription, response.describe()));
                    log.debug("HTTP {} {} -> {} {}",
                            request.getMethod(), request.getPath(), response.status(), response.statusText());
                    Allure.addAttachment("HTTP response", "text/plain", response.describe());
                    return response;
                } finally {
                    rawResponse.dispose();
                }
            } catch (PlaywrightException e) {
                lastError = e;
                if (attempt == maxAttempts) {
                    exchanges.add(new ApiExchange(requestDescription, "ERROR: " + e.getMessage()));
                    throw e;
                }
                log.debug("Повтор HTTP {} {}: попытка {} не удалась: {}",
                        request.getMethod(), request.getPath(), attempt, e.getMessage());
                Allure.addAttachment("HTTP retry", "text/plain",
                        "Попытка " + attempt + " не удалась: " + e.getMessage());
                sleepBeforeRetry(attempt);
            }
        }
        throw lastError;
    }

    private RequestOptions buildOptions(ApiRequest request) {
        RequestOptions options = RequestOptions.create()
                .setMethod(request.getMethod())
                .setFailOnStatusCode(request.isFailOnStatusCode())
                .setTimeout(request.getTimeoutMs());
        request.getHeaders().forEach(options::setHeader);
        request.getQueryParams().forEach(options::setQueryParam);
        if (!request.getCookies().isEmpty()) {
            options.setHeader("Cookie", request.cookieHeader());
        }
        if (request.getBody() != null) {
            options.setData(request.getBody());
        }
        return options;
    }

    private void sleepBeforeRetry(int attempt) {
        try {
            Thread.sleep(200L * attempt);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new PlaywrightException("HTTP-запрос прерван во время повтора", e);
        }
    }

    public String baseUrl() {
        return baseUrl;
    }

    public List<ApiExchange> exchanges() {
        return List.copyOf(exchanges);
    }

    @Override
    public void close() {
        log.debug("Закрываю API-клиент для '{}'", baseUrl);
        context.dispose();
    }

    static String maskSecrets(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        return SECRET_JSON_FIELD.matcher(value).replaceAll("$1\"***\"");
    }

    static boolean isSensitiveHeader(String name) {
        if (name == null) {
            return false;
        }
        String normalized = name.toLowerCase();
        return normalized.contains("authorization")
                || normalized.contains("cookie")
                || normalized.contains("token")
                || normalized.contains("secret")
                || normalized.contains("password");
    }

    static String prettyJson(String value) {
        try {
            Object parsed = GSON.fromJson(value, Object.class);
            return PRETTY_GSON.toJson(parsed);
        } catch (Exception e) {
            return value;
        }
    }

    static String urlWithQuery(String baseUrl, String path, Map<String, String> queryParams) {
        StringBuilder url = new StringBuilder(path.startsWith("http") ? path : baseUrl + path);
        if (!queryParams.isEmpty()) {
            url.append('?');
            boolean first = true;
            for (Map.Entry<String, String> entry : queryParams.entrySet()) {
                if (!first) {
                    url.append('&');
                }
                first = false;
                url.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
                        .append('=')
                        .append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
            }
        }
        return url.toString();
    }
}
