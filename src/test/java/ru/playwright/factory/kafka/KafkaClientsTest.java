package ru.playwright.factory.kafka;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.playwright.factory.config.TestConfigProvider;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("QA Platform")
@Feature("Kafka")
class KafkaClientsTest {

    @Test
    @DisplayName("KafkaClients загружает несколько кластеров из конфигурации стенда")
    void loadsMultipleClustersFromConfig() {
        KafkaClients clients = KafkaClients.fromProperties(TestConfigProvider.allProperties());
        try {
            assertEquals(Set.of("primary", "analytics"), clients.clusterNames());
            assertEquals("localhost:9092", clients.cluster("primary").config().bootstrapServers());
            assertEquals("localhost:9094", clients.cluster("analytics").config().bootstrapServers());
            assertEquals("qa-platform-primary",
                    clients.cluster("primary").config().properties().get("client.id"));
            assertEquals("qa-platform-analytics",
                    clients.cluster("analytics").config().properties().get("client.id"));
        } finally {
            clients.close();
        }
    }

    @Test
    @DisplayName("KafkaClients поддерживает произвольное число кластеров с изолированными настройками")
    void supportsCustomClusters() {
        Map<String, KafkaClusterConfig> configs = new LinkedHashMap<>();
        configs.put("cluster-a", KafkaClusterConfig.builder("cluster-a")
                .bootstrapServers("broker-a:9092")
                .clientId("client-a")
                .securityProtocol("PLAINTEXT")
                .build());
        configs.put("cluster-b", KafkaClusterConfig.builder("cluster-b")
                .bootstrapServers("broker-b:9092")
                .clientId("client-b")
                .securityProtocol("SASL_SSL")
                .saslMechanism("PLAIN")
                .saslJaasConfig("org.apache.kafka.common.security.plain.PlainLoginModule required "
                        + "username=\"user\" password=\"pass\";")
                .build());

        KafkaClients clients = KafkaClients.fromConfigs(configs);
        try {
            assertEquals(Set.of("cluster-a", "cluster-b"), clients.clusterNames());
            assertEquals("broker-a:9092", clients.cluster("cluster-a").config().bootstrapServers());
            assertEquals("broker-b:9092", clients.cluster("cluster-b").config().bootstrapServers());
            assertEquals("client-a", clients.cluster("cluster-a").config().properties().get("client.id"));
            assertEquals("SASL_SSL", clients.cluster("cluster-b").config().properties().get("security.protocol"));
            assertEquals("PLAIN", clients.cluster("cluster-b").config().properties().get("sasl.mechanism"));
        } finally {
            clients.close();
        }
    }

    @Test
    @DisplayName("KafkaClients сообщает о неизвестном кластере со списком доступных")
    void unknownClusterFailsWithAvailableList() {
        Map<String, String> properties = Map.of(
                "kafka.clusters", "primary,secondary",
                "kafka.primary.bootstrap.servers", "localhost:9092",
                "kafka.secondary.bootstrap.servers", "localhost:9094");
        KafkaClients clients = KafkaClients.fromProperties(properties);
        try {
            IllegalArgumentException error = assertThrows(
                    IllegalArgumentException.class, () -> clients.cluster("missing"));
            assertTrue(error.getMessage().contains("primary"));
            assertTrue(error.getMessage().contains("secondary"));
        } finally {
            clients.close();
        }
    }

    @Test
    @DisplayName("KafkaClusterConfig требует bootstrap.servers и список кластеров")
    void validatesConfiguration() {
        assertThrows(IllegalArgumentException.class,
                () -> KafkaClusterConfig.builder("broken").build());
        assertThrows(IllegalArgumentException.class,
                () -> KafkaClients.fromProperties(Map.of()));
        assertThrows(IllegalArgumentException.class,
                () -> KafkaClients.fromProperties(Map.of("kafka.clusters", "primary")));
    }
}
