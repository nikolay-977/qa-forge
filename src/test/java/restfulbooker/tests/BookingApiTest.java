package restfulbooker.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import restfulbooker.base.BaseApiTest;
import restfulbooker.models.Booking;
import restfulbooker.models.BookingDates;

import java.util.Map;


@Epic("Restful Booker API")
@Feature("Booking management")
class BookingApiTest extends BaseApiTest {

    @Test
    @DisplayName("GET /booking возвращает непустой список идентификаторов")
    @Story("Получение списка бронирований")
    @Severity(SeverityLevel.CRITICAL)
    void getBookingIds() {
        client.getBookingIds()
                .assertStatus(200)
                .assertHeaderContains("content-type", "application/json")
                .assertJsonArrayNotEmpty();
    }

    @Test
    @DisplayName("GET /booking с фильтром возвращает созданное бронирование")
    @Story("Фильтрация бронирований")
    @Severity(SeverityLevel.NORMAL)
    void filterBookingIds() {
        String firstname = "Filter" + System.nanoTime() % 100000;
        Booking booking = defaultBooking(firstname, "Tester");
        int bookingId = createBooking(booking)
                .assertStatus(200)
                .jsonInt("bookingid");

        client.getBookingIds(Map.of("firstname", firstname, "lastname", "Tester"))
                .assertStatus(200)
                .assertJsonArrayFieldContains("bookingid", bookingId);
    }

    @Test
    @DisplayName("POST /booking создаёт бронирование и возвращает его данные")
    @Story("Создание бронирования")
    @Severity(SeverityLevel.BLOCKER)
    void createBooking() {
        Booking booking = defaultBooking("Ivan", "Testov");

        createBooking(booking)
                .assertStatus(200)
                .assertHeaderContains("content-type", "application/json")
                .assertJsonIntGreaterThan("bookingid", 0)
                .assertJsonPath("booking.firstname", booking.firstname())
                .assertJsonPath("booking.lastname", booking.lastname())
                .assertJsonPath("booking.totalprice", booking.totalprice())
                .assertJsonPath("booking.depositpaid", booking.depositpaid())
                .assertJsonPath("booking.bookingdates.checkin", booking.bookingdates().checkin())
                .assertJsonPath("booking.bookingdates.checkout", booking.bookingdates().checkout())
                .assertJsonPath("booking.additionalneeds", booking.additionalneeds());
    }

    @Test
    @DisplayName("GET /booking/{id} возвращает ранее созданное бронирование")
    @Story("Получение бронирования")
    @Severity(SeverityLevel.CRITICAL)
    void getBookingById() {
        Booking booking = defaultBooking("Petr", "Petrov");
        int bookingId = createBooking(booking)
                .assertStatus(200)
                .jsonInt("bookingid");

        client.getBooking(bookingId)
                .assertStatus(200)
                .assertJsonPath("firstname", booking.firstname())
                .assertJsonPath("lastname", booking.lastname())
                .assertJsonPath("totalprice", booking.totalprice())
                .assertJsonPath("depositpaid", booking.depositpaid())
                .assertJsonPath("bookingdates.checkin", booking.bookingdates().checkin())
                .assertJsonPath("bookingdates.checkout", booking.bookingdates().checkout())
                .assertJsonPath("additionalneeds", booking.additionalneeds());
    }

    @Test
    @DisplayName("PUT /booking/{id} полностью обновляет бронирование с токеном")
    @Story("Обновление бронирования")
    @Severity(SeverityLevel.CRITICAL)
    void updateBooking() {
        Booking original = defaultBooking("Ivan", "Ivanov");
        int bookingId = createBooking(original)
                .assertStatus(200)
                .jsonInt("bookingid");
        Booking updated = Booking.builder()
                .firstname("Sergey")
                .lastname("Sidorov")
                .totalprice(250)
                .depositpaid(false)
                .bookingdates(BookingDates.of("2026-02-10", "2026-02-15"))
                .additionalneeds("Dinner")
                .build();

        client.authenticate();
        client.updateBooking(bookingId, updated)
                .assertStatus(200)
                .assertJsonPath("firstname", updated.firstname())
                .assertJsonPath("lastname", updated.lastname())
                .assertJsonPath("totalprice", updated.totalprice())
                .assertJsonPath("depositpaid", updated.depositpaid())
                .assertJsonPath("bookingdates.checkin", updated.bookingdates().checkin())
                .assertJsonPath("bookingdates.checkout", updated.bookingdates().checkout())
                .assertJsonPath("additionalneeds", updated.additionalneeds());

        client.getBooking(bookingId)
                .assertStatus(200)
                .assertJsonPath("firstname", updated.firstname())
                .assertJsonPath("totalprice", updated.totalprice());
    }

    @Test
    @DisplayName("PATCH /booking/{id} частично обновляет переданные поля")
    @Story("Частичное обновление бронирования")
    @Severity(SeverityLevel.NORMAL)
    void partialUpdateBooking() {
        Booking original = defaultBooking("Oleg", "Orlov");
        int bookingId = createBooking(original)
                .assertStatus(200)
                .jsonInt("bookingid");

        client.authenticate();
        client.partialUpdateBooking(bookingId, Map.of(
                        "firstname", "Partial",
                        "additionalneeds", "Lunch"))
                .assertStatus(200)
                .assertJsonPath("firstname", "Partial")
                .assertJsonPath("lastname", original.lastname())
                .assertJsonPath("totalprice", original.totalprice())
                .assertJsonPath("depositpaid", original.depositpaid())
                .assertJsonPath("bookingdates.checkin", original.bookingdates().checkin())
                .assertJsonPath("bookingdates.checkout", original.bookingdates().checkout())
                .assertJsonPath("additionalneeds", "Lunch");
    }

    @Test
    @DisplayName("DELETE /booking/{id} удаляет бронирование")
    @Story("Удаление бронирования")
    @Severity(SeverityLevel.CRITICAL)
    void deleteBooking() {
        int bookingId = createBooking(defaultBooking("Nikolay", "Kostin"))
                .assertStatus(200)
                .jsonInt("bookingid");
        client.authenticate();

        deleteBooking(bookingId)
                .assertStatus(201)
                .assertBodyContains("Created");

        client.getBooking(bookingId)
                .assertStatus(404);
    }

    @Test
    @DisplayName("GET /booking/{id} для несуществующего бронирования возвращает 404")
    @Story("Отрицательные сценарии")
    @Severity(SeverityLevel.NORMAL)
    void getNonExistentBooking() {
        client.getBooking(999_999_999)
                .assertStatus(404);
    }

    @Test
    @DisplayName("PUT /booking/{id} без токена возвращает 403")
    @Story("Отрицательные сценарии")
    @Severity(SeverityLevel.NORMAL)
    void updateBookingWithoutToken() {
        Booking original = defaultBooking("Unauth", "Update");
        int bookingId = createBooking(original)
                .assertStatus(200)
                .jsonInt("bookingid");

        client.updateBooking(bookingId, changedBooking())
                .assertStatus(403);
    }

    @Test
    @DisplayName("PUT /booking/{id} с неверным токеном возвращает 403")
    @Story("Отрицательные сценарии")
    @Severity(SeverityLevel.NORMAL)
    void updateBookingWithInvalidToken() {
        Booking original = defaultBooking("Invalid", "Token");
        int bookingId = createBooking(original)
                .assertStatus(200)
                .jsonInt("bookingid");

        client.withToken("invalid-token")
                .updateBooking(bookingId, changedBooking())
                .assertStatus(403);
    }

    @Test
    @DisplayName("DELETE /booking/{id} без токена возвращает 403")
    @Story("Отрицательные сценарии")
    @Severity(SeverityLevel.NORMAL)
    void deleteBookingWithoutToken() {
        int bookingId = createBooking(defaultBooking("Unauth", "Delete"))
                .assertStatus(200)
                .jsonInt("bookingid");

        client.deleteBooking(bookingId)
                .assertStatus(403);
    }

    private Booking defaultBooking(String firstname, String lastname) {
        return Booking.builder()
                .firstname(firstname)
                .lastname(lastname)
                .totalprice(150)
                .depositpaid(true)
                .bookingdates(BookingDates.of("2026-01-01", "2026-01-05"))
                .additionalneeds("Breakfast")
                .build();
    }

    private Booking changedBooking() {
        return Booking.builder()
                .firstname("Changed")
                .lastname("Booking")
                .totalprice(200)
                .depositpaid(false)
                .bookingdates(BookingDates.of("2026-03-01", "2026-03-03"))
                .additionalneeds("None")
                .build();
    }
}
