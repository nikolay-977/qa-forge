package ru.qaforge.kafka;

import io.qameta.allure.Step;
import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.ListTopicsOptions;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.KafkaFuture;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public final class KafkaClient implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(KafkaClient.class);
    private static final int DEFAULT_TIMEOUT_MS = 10_000;

    private final KafkaClusterConfig config;
    private volatile Producer<String, String> producer;

    public KafkaClient(KafkaClusterConfig config) {
        this.config = config;
        log.debug("Создаю Kafka-клиент для кластера '{}' (bootstrap={})",
                config.name(), config.bootstrapServers());
    }

    public KafkaClusterConfig config() {
        return config;
    }

    public String clusterName() {
        return config.name();
    }

    @Step("Получаю список топиков Kafka-кластера")
    public List<String> listTopics() {
        try (Admin admin = AdminClient.create(config.toProperties())) {
            Set<String> names = await(
                    admin.listTopics(new ListTopicsOptions().timeoutMs(DEFAULT_TIMEOUT_MS)).names(),
                    "получение списка топиков");
            List<String> result = new ArrayList<>(names);
            result.sort(String::compareTo);
            log.debug("Кластер '{}': получено топиков {}", config.name(), result.size());
            return result;
        }
    }

    @Step("Проверяю наличие топика '{0}' в Kafka-кластере")
    public boolean topicExists(String topic) {
        return listTopics().contains(topic);
    }

    @Step("Создаю топик '{0}' (partitions={1}, replicationFactor={2}) в Kafka-кластере")
    public void createTopic(String topic, int partitions, short replicationFactor) {
        try (Admin admin = AdminClient.create(config.toProperties())) {
            await(admin.createTopics(List.of(new NewTopic(topic, partitions, replicationFactor))).all(),
                    "создание топика '" + topic + "'");
            log.debug("Кластер '{}': создан топик '{}'", config.name(), topic);
        }
    }

    @Step("Удаляю топик '{0}' из Kafka-кластера")
    public void deleteTopic(String topic) {
        try (Admin admin = AdminClient.create(config.toProperties())) {
            await(admin.deleteTopics(List.of(topic)).all(), "удаление топика '" + topic + "'");
            log.debug("Кластер '{}': удалён топик '{}'", config.name(), topic);
        }
    }

    @Step("Отправляю сообщение в топик '{0}' с ключом '{1}'")
    public RecordMetadata send(String topic, String key, String value) {
        try {
            RecordMetadata metadata = producer()
                    .send(new ProducerRecord<>(topic, key, value))
                    .get(DEFAULT_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            producer().flush();
            log.debug("Кластер '{}': отправлено сообщение в топик '{}' (partition={}, offset={})",
                    config.name(), topic, metadata.partition(), metadata.offset());
            return metadata;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new KafkaClientException("Отправка сообщения в Kafka была прервана", e);
        } catch (ExecutionException | TimeoutException e) {
            throw new KafkaClientException(
                    "Не удалось отправить сообщение в топик '" + topic
                            + "' кластера '" + config.name() + "'", e);
        }
    }

    public RecordMetadata send(String topic, String value) {
        return send(topic, null, value);
    }

    @Step("Читаю до {2} сообщений из топика '{0}'")
    public List<ConsumerRecord<String, String>> poll(String topic, String groupId,
                                                     int maxRecords, Duration timeout) {
        Properties properties = config.toProperties();
        properties.putIfAbsent(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        properties.putIfAbsent(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        properties.putIfAbsent(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        properties.putIfAbsent(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
        properties.put(ConsumerConfig.GROUP_ID_CONFIG,
                groupId == null || groupId.isBlank() ? "qa-platform-" + config.name() : groupId);

        List<ConsumerRecord<String, String>> records = new ArrayList<>();
        long deadline = System.nanoTime() + timeout.toNanos();
        try (Consumer<String, String> consumer = new KafkaConsumer<>(properties)) {
            consumer.subscribe(List.of(topic));
            while (records.size() < maxRecords) {
                long remainingNanos = deadline - System.nanoTime();
                if (remainingNanos <= 0) {
                    break;
                }
                Duration pollTimeout = Duration.ofMillis(
                        Math.max(1, Math.min(500, TimeUnit.NANOSECONDS.toMillis(remainingNanos))));
                ConsumerRecords<String, String> batch = consumer.poll(pollTimeout);
                for (ConsumerRecord<String, String> record : batch) {
                    records.add(record);
                    if (records.size() >= maxRecords) {
                        break;
                    }
                }
            }
        }
        log.debug("Кластер '{}': прочитано {} сообщений из топика '{}'",
                config.name(), records.size(), topic);
        return records;
    }

    public List<ConsumerRecord<String, String>> poll(String topic, int maxRecords, Duration timeout) {
        return poll(topic, null, maxRecords, timeout);
    }

    @Step("Читаю последние до {2} сообщений из топика '{0}'")
    public List<ConsumerRecord<String, String>> pollLatest(String topic, String groupId,
                                                           int maxRecords, Duration timeout) {
        Properties properties = config.toProperties();
        properties.putIfAbsent(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        properties.putIfAbsent(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        properties.putIfAbsent(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
        properties.put(ConsumerConfig.GROUP_ID_CONFIG,
                groupId == null || groupId.isBlank() ? "qa-platform-latest-" + config.name() : groupId);

        List<ConsumerRecord<String, String>> records = new ArrayList<>();
        long deadline = System.nanoTime() + timeout.toNanos();
        try (Consumer<String, String> consumer = new KafkaConsumer<>(properties)) {
            List<TopicPartition> partitions = new ArrayList<>();
            for (var info : consumer.partitionsFor(topic)) {
                partitions.add(new TopicPartition(topic, info.partition()));
            }
            if (partitions.isEmpty()) {
                return records;
            }
            consumer.assign(partitions);
            Map<TopicPartition, Long> endOffsets = consumer.endOffsets(partitions);
            Map<TopicPartition, Long> startOffsets = new HashMap<>();
            for (TopicPartition partition : partitions) {
                long end = endOffsets.getOrDefault(partition, 0L);
                startOffsets.put(partition, Math.max(0L, end - maxRecords));
            }
            consumer.assign(partitions);
            startOffsets.forEach(consumer::seek);
            while (records.size() < maxRecords) {
                long remainingNanos = deadline - System.nanoTime();
                if (remainingNanos <= 0) {
                    break;
                }
                Duration pollTimeout = Duration.ofMillis(
                        Math.max(1, Math.min(500, TimeUnit.NANOSECONDS.toMillis(remainingNanos))));
                ConsumerRecords<String, String> batch = consumer.poll(pollTimeout);
                if (batch.isEmpty()) {
                    Map<TopicPartition, Long> currentEnds = consumer.endOffsets(partitions);
                    boolean caughtUp = partitions.stream()
                            .allMatch(partition -> consumer.position(partition)
                                    >= currentEnds.getOrDefault(partition, 0L));
                    if (caughtUp) {
                        break;
                    }
                    continue;
                }
                for (ConsumerRecord<String, String> record : batch) {
                    records.add(record);
                    if (records.size() >= maxRecords) {
                        break;
                    }
                }
            }
        }
        log.debug("Кластер '{}': прочитано {} последних сообщений из топика '{}'",
                config.name(), records.size(), topic);
        return records;
    }

    public List<ConsumerRecord<String, String>> pollLatest(String topic, int maxRecords, Duration timeout) {
        return pollLatest(topic, null, maxRecords, timeout);
    }

    private synchronized Producer<String, String> producer() {
        if (producer == null) {
            Properties properties = config.toProperties();
            properties.putIfAbsent(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
            properties.putIfAbsent(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
            producer = new KafkaProducer<>(properties);
        }
        return producer;
    }

    private <T> T await(KafkaFuture<T> future, String operation) {
        try {
            return future.get(DEFAULT_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new KafkaClientException("Операция '" + operation + "' была прервана", e);
        } catch (ExecutionException | TimeoutException e) {
            throw new KafkaClientException(
                    "Ошибка Kafka-кластера '" + config.name() + "' при операции: " + operation, e);
        }
    }

    @Override
    @Step("Закрываю Kafka-клиент кластера")
    public void close() {
        Producer<String, String> current = producer;
        if (current != null) {
            producer = null;
            try {
                current.close(Duration.ofSeconds(5));
            } catch (Exception e) {
                log.debug("Ошибка при закрытии Kafka producer кластера '{}': {}", config.name(), e.getMessage());
            }
        }
        log.debug("Kafka-клиент кластера '{}' закрыт", config.name());
    }
}
