package ru.playwright.factory.kafka;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

public final class KafkaClusterConfig {

    private final String name;
    private final Map<String, Object> properties;

    private KafkaClusterConfig(String name, Map<String, Object> properties) {
        this.name = name;
        this.properties = Collections.unmodifiableMap(new LinkedHashMap<>(properties));
    }

    public static Builder builder(String name) {
        return new Builder(name);
    }

    public static Map<String, KafkaClusterConfig> fromProperties(Map<String, String> properties) {
        String rawClusters = properties.get("kafka.clusters");
        if (rawClusters == null || rawClusters.isBlank()) {
            throw new IllegalArgumentException("Не задан список Kafka-кластеров: kafka.clusters");
        }
        Map<String, KafkaClusterConfig> configs = new LinkedHashMap<>();
        for (String rawName : rawClusters.split(",")) {
            String clusterName = rawName.trim();
            if (clusterName.isEmpty()) {
                continue;
            }
            String prefix = "kafka." + clusterName + ".";
            Map<String, Object> clusterProperties = new LinkedHashMap<>();
            for (Map.Entry<String, String> entry : properties.entrySet()) {
                if (entry.getKey().startsWith(prefix)) {
                    clusterProperties.put(entry.getKey().substring(prefix.length()), entry.getValue());
                }
            }
            if (clusterProperties.isEmpty()) {
                throw new IllegalArgumentException(
                        "Не найдены настройки Kafka-кластера '" + clusterName + "' с префиксом " + prefix);
            }
            configs.put(clusterName, new KafkaClusterConfig(clusterName, clusterProperties));
        }
        if (configs.isEmpty()) {
            throw new IllegalArgumentException("Не настроен ни один Kafka-кластер");
        }
        return Collections.unmodifiableMap(configs);
    }

    public String name() {
        return name;
    }

    public String bootstrapServers() {
        Object value = properties.get("bootstrap.servers");
        return value == null ? null : value.toString();
    }

    public Map<String, Object> properties() {
        return properties;
    }

    public Properties toProperties() {
        Properties result = new Properties();
        result.putAll(properties);
        return result;
    }

    public static final class Builder {

        private final String name;
        private final Map<String, Object> properties = new LinkedHashMap<>();

        private Builder(String name) {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Имя Kafka-кластера не должно быть пустым");
            }
            this.name = name;
        }

        public Builder bootstrapServers(String bootstrapServers) {
            properties.put("bootstrap.servers", bootstrapServers);
            return this;
        }

        public Builder clientId(String clientId) {
            properties.put("client.id", clientId);
            return this;
        }

        public Builder securityProtocol(String securityProtocol) {
            properties.put("security.protocol", securityProtocol);
            return this;
        }

        public Builder saslMechanism(String saslMechanism) {
            properties.put("sasl.mechanism", saslMechanism);
            return this;
        }

        public Builder saslJaasConfig(String saslJaasConfig) {
            properties.put("sasl.jaas.config", saslJaasConfig);
            return this;
        }

        public Builder property(String key, Object value) {
            properties.put(key, value);
            return this;
        }

        public Builder properties(Map<String, ?> values) {
            properties.putAll(values);
            return this;
        }

        public KafkaClusterConfig build() {
            Object bootstrap = properties.get("bootstrap.servers");
            if (bootstrap == null || bootstrap.toString().isBlank()) {
                throw new IllegalArgumentException(
                        "Для Kafka-кластера '" + name + "' не задан bootstrap.servers");
            }
            return new KafkaClusterConfig(name, properties);
        }
    }
}
