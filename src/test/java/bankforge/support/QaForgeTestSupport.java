package bankforge.support;

import org.junit.jupiter.api.Assumptions;
import ru.qaforge.config.TestConfigProvider;

import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

public final class QaForgeTestSupport {

    private QaForgeTestSupport() {
    }

    public static Map<String, String> databaseProperties() {
        return prefix("bankforge.db.", "db.");
    }

    public static Map<String, String> kafkaProperties() {
        return prefix("bankforge.kafka.", "kafka.");
    }

    public static Map<String, String> prefix(String sourcePrefix, String targetPrefix) {
        Map<String, String> result = new LinkedHashMap<>();
        TestConfigProvider.allProperties().forEach((key, value) -> {
            if (key.startsWith(sourcePrefix)) {
                result.put(targetPrefix + key.substring(sourcePrefix.length()), value);
            }
        });
        return result;
    }

    public static boolean isAppAvailable() {
        String url = TestConfigProvider.get().qaforgeUrl() + "/api/health";
        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(2))
                    .build();
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(2))
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isPostgresAvailable() {
        Map<String, String> props = TestConfigProvider.allProperties();
        String url = props.get("bankforge.db.buyer.url");
        String user = props.getOrDefault("bankforge.db.buyer.username", "");
        String password = props.getOrDefault("bankforge.db.buyer.password", "");
        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            return connection.isValid(2);
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isKafkaAvailable() {
        String bootstrap = TestConfigProvider.allProperties().get("bankforge.kafka.primary.bootstrap.servers");
        if (bootstrap == null || bootstrap.isBlank()) {
            return false;
        }
        String first = bootstrap.split(",")[0].trim();
        int colon = first.lastIndexOf(':');
        String host = colon > 0 ? first.substring(0, colon) : first;
        int port = colon > 0 ? Integer.parseInt(first.substring(colon + 1)) : 9092;
        try (Socket socket = new Socket()) {
            socket.connect(new java.net.InetSocketAddress(host, port), 1500);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static void assumeAppAvailable() {
        Assumptions.assumeTrue(isAppAvailable(),
                "qa-forge app недоступен по " + TestConfigProvider.get().qaforgeUrl());
    }

    public static void assumePostgresAvailable() {
        assumeAppAvailable();
        Assumptions.assumeTrue(isPostgresAvailable(),
                "PostgreSQL qa-forge недоступен (запустите docker compose в qa-forge)");
    }

    public static void assumeKafkaAvailable() {
        assumeAppAvailable();
        Assumptions.assumeTrue(isKafkaAvailable(),
                "Kafka qa-forge недоступна (запустите docker compose в qa-forge)");
    }
}
