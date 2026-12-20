package restfulbooker.base;

import org.junit.jupiter.api.extension.ExtendWith;
import ru.playwright.factory.listener.TestFailureWatcher;

import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import restfulbooker.api.RestfulBookerClient;
import ru.playwright.factory.config.TestConfig;
import ru.playwright.factory.config.TestConfigProvider;
import ru.playwright.factory.listener.FailureArtifactProvider;
import ru.playwright.factory.listener.FailureArtifacts;
import restfulbooker.models.Booking;
import ru.playwright.factory.api.ApiResponse;

import java.util.LinkedHashSet;
import java.util.Set;

@ExtendWith(TestFailureWatcher.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseApiTest implements FailureArtifactProvider {

    private static final Logger log = LoggerFactory.getLogger(BaseApiTest.class);

    protected final TestConfig config = TestConfigProvider.get();
    protected Playwright playwright;
    protected RestfulBookerClient client;
    private final Set<Integer> createdBookingIds = new LinkedHashSet<>();

    @BeforeAll
    void setUpAll() {
        playwright = Playwright.create();
    }

    @BeforeEach
    void setUpApiClient(TestInfo testInfo) {
        log.info("Старт API-теста: {}", testInfo.getDisplayName());
        client = new RestfulBookerClient(playwright);
    }

    @AfterEach
    void tearDownApiClient(TestInfo testInfo) {
        log.info("Завершение API-теста: {}", testInfo.getDisplayName());
        try {
            if (client != null && !createdBookingIds.isEmpty()) {
                client.authenticate();
                for (Integer bookingId : createdBookingIds) {
                    client.deleteBooking(bookingId);
                }
            }
        } catch (Exception ignored) {
        } finally {
            createdBookingIds.clear();
            if (client != null) {
                client.close();
            }
        }
    }

    @AfterAll
    void tearDownAll() {
        if (playwright != null) {
            playwright.close();
        }
    }

    @Override
    public FailureArtifacts collectFailureArtifacts() {
        log.info("Собираю API-обмены для упавшего теста");
        if (client == null) {
            return FailureArtifacts.empty();
        }
        return FailureArtifacts.apiOnly(client.api().exchanges());
    }

    protected ApiResponse createBooking(Booking booking) {
        ApiResponse response = client.createBooking(booking);
        if (response.status() >= 200 && response.status() < 300) {
            try {
                createdBookingIds.add(response.jsonInt("bookingid"));
            } catch (Exception ignored) {
            }
        }
        return response;
    }

    protected ApiResponse deleteBooking(int bookingId) {
        ApiResponse response = client.deleteBooking(bookingId);
        if ((response.status() >= 200 && response.status() < 300) || response.status() == 404) {
            createdBookingIds.remove(bookingId);
        }
        return response;
    }
}