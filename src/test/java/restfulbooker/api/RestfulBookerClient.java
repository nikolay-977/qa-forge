package restfulbooker.api;

import com.microsoft.playwright.Playwright;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import restfulbooker.models.Booking;
import ru.qaforge.config.TestConfig;
import ru.qaforge.config.TestConfigProvider;
import ru.qaforge.api.ApiClient;
import ru.qaforge.api.ApiRequest;
import ru.qaforge.api.ApiResponse;

import java.util.Map;

import static io.qameta.allure.model.Parameter.Mode.MASKED;

public final class RestfulBookerClient implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(RestfulBookerClient.class);

    private final TestConfig config = TestConfigProvider.get();
    private final ApiClient api;
    private String token;

    public RestfulBookerClient(Playwright playwright) {
        log.info("Создаю API-клиент Restful Booker: {}", config.restfulBookerUrl());
        this.api = ApiClient.create(playwright, config.restfulBookerUrl(),
                config.apiTimeoutMs(), config.apiMaxAttempts());
    }

    @Step("Авторизуюсь в Restful Booker")
    public RestfulBookerClient authenticate() {
        log.info("POST /auth (учётные данные из конфига)");
        ApiResponse response = authenticate(config.restfulBookerUsername(), config.restfulBookerPassword())
                .assertStatus(200)
                .assertJsonStringNotEmpty("token");
        this.token = response.jsonString("token");
        return this;
    }

    @Step("Авторизуюсь в Restful Booker с логином '{0}'")
    public ApiResponse authenticate(String username, @Param(mode = MASKED) String password) {
        log.info("POST /auth (username='{}')", username);
        return api.post("/auth")
                .bodyMasked(Map.of("username", username, "password", password))
                .send();
    }

    @Step("Устанавливаю токен авторизации")
    public RestfulBookerClient withToken(@Param(mode = MASKED) String token) {
        log.info("Устанавливаю токен авторизации Restful Booker");
        this.token = token;
        return this;
    }

    public String token() {
        return token;
    }

    public boolean isAuthenticated() {
        return token != null && !token.isBlank();
    }

    @Step("Проверяю, что клиент авторизован")
    public RestfulBookerClient assertAuthenticated() {
        if (!isAuthenticated()) {
            throw new AssertionError("Ожидался непустой токен авторизации");
        }
        return this;
    }

    @Step("Проверяю доступность сервиса (GET /ping)")
    public ApiResponse ping() {
        log.info("GET /ping");
        return api.get("/ping").send();
    }

    @Step("Получаю список идентификаторов бронирований")
    public ApiResponse getBookingIds() {
        log.info("GET /booking");
        return api.get("/booking").send();
    }

    @Step("Получаю идентификаторы бронирований по фильтру {0}")
    public ApiResponse getBookingIds(Map<String, ?> filters) {
        log.info("GET /booking с фильтрами {}", filters);
        ApiRequest request = api.get("/booking");
        filters.forEach(request::query);
        return request.send();
    }

    @Step("Создаю бронирование {0}")
    public ApiResponse createBooking(Booking booking) {
        log.info("POST /booking");
        return api.post("/booking")
                .body(booking)
                .send();
    }

    @Step("Получаю бронирование по id={0}")
    public ApiResponse getBooking(int bookingId) {
        log.info("GET /booking/{}", bookingId);
        return api.get("/booking/" + bookingId).send();
    }

    @Step("Обновляю бронирование id={0} данными {1}")
    public ApiResponse updateBooking(int bookingId, Booking booking) {
        log.info("PUT /booking/{}", bookingId);
        ApiRequest request = api.put("/booking/" + bookingId).body(booking);
        addTokenCookie(request);
        return request.send();
    }

    @Step("Частично обновляю бронирование id={0} полями {1}")
    public ApiResponse partialUpdateBooking(int bookingId, Map<String, ?> fields) {
        log.info("PATCH /booking/{}", bookingId);
        ApiRequest request = api.patch("/booking/" + bookingId).body(fields);
        addTokenCookie(request);
        return request.send();
    }

    @Step("Удаляю бронирование id={0}")
    public ApiResponse deleteBooking(int bookingId) {
        log.info("DELETE /booking/{}", bookingId);
        ApiRequest request = api.delete("/booking/" + bookingId);
        addTokenCookie(request);
        return request.send();
    }

    public ApiClient api() {
        return api;
    }

    private void addTokenCookie(ApiRequest request) {
        if (isAuthenticated()) {
            request.cookie("token", token);
        }
    }

    @Override
    @Step("Закрываю API-клиент Restful Booker")
    public void close() {
        api.close();
    }
}
