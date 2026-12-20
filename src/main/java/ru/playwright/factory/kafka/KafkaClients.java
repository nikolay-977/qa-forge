package ru.playwright.factory.kafka;

import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class KafkaClients implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(KafkaClients.class);

    private final Map<String, KafkaClient> clients;

    private KafkaClients(Map<String, KafkaClient> clients) {
        this.clients = Collections.unmodifiableMap(clients);
    }

    public static KafkaClients fromProperties(Map<String, String> properties) {
        return fromConfigs(KafkaClusterConfig.fromProperties(properties));
    }

    public static KafkaClients fromConfigs(Map<String, KafkaClusterConfig> configs) {
        if (configs == null || configs.isEmpty()) {
            throw new IllegalArgumentException("Не задано ни одной конфигурации Kafka-кластера");
        }
        Map<String, KafkaClient> clients = new LinkedHashMap<>();
        configs.forEach((name, config) -> clients.put(name, new KafkaClient(config)));
        log.debug("Создан менеджер Kafka-кластеров: {}", clients.keySet());
        return new KafkaClients(clients);
    }

    @Step("Получаю Kafka-клиент кластера '{0}'")
    public KafkaClient cluster(String name) {
        KafkaClient client = clients.get(name);
        if (client == null) {
            throw new IllegalArgumentException(
                    "Kafka-кластер '" + name + "' не настроен. Доступны: " + clients.keySet());
        }
        return client;
    }

    public Set<String> clusterNames() {
        return clients.keySet();
    }

    @Override
    @Step("Закрываю все Kafka-клиенты")
    public void close() {
        clients.values().forEach(KafkaClient::close);
    }
}
