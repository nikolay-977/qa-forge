package bankforge.tests.kafka;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import bankforge.base.BaseQaForgeApiTest;
import bankforge.support.QaForgeTestSupport;
import bankforge.support.QaForgeWorkflow;
import ru.qaforge.kafka.KafkaClient;
import ru.qaforge.kafka.KafkaClients;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("QA Forge Kafka")
@Feature("События ипотечной платформы в Kafka")
class QaForgeKafkaTest extends BaseQaForgeApiTest {

    private static final String PRIMARY_TOPIC = "mortgage-events";
    private static final String AUDIT_TOPIC = "audit-events";

    private KafkaClients kafka;

    @BeforeEach
    void setUpKafka() {
        QaForgeTestSupport.assumeKafkaAvailable();
        kafka = KafkaClients.fromProperties(QaForgeTestSupport.kafkaProperties());
    }

    @AfterEach
    void tearDownKafka() {
        if (kafka != null) {
            kafka.close();
        }
    }

    @Test
    @DisplayName("Кластеры primary и audit доступны и содержат топики приложения")
    @Story("Инфраструктура Kafka")
    @Severity(SeverityLevel.BLOCKER)
    void clustersAndTopicsAreAvailable() {
        assertEquals(Set.of("primary", "audit"), kafka.clusterNames());
        assertTrue(kafka.cluster("primary").topicExists(PRIMARY_TOPIC));
        assertTrue(kafka.cluster("audit").topicExists(AUDIT_TOPIC));
    }

    @Test
    @DisplayName("Создание заявки публикует событие APPLICATION_CREATED в primary и audit")
    @Story("События заявки")
    @Severity(SeverityLevel.BLOCKER)
    void applicationCreationEventPublishedToBothClusters() {
        int applicationId = QaForgeWorkflow.createApplication(client, "APARTMENT",
                "г. Москва, ул. Кафковая, д. 19", new BigDecimal("5000000"));

        String key = "APPLICATION:" + applicationId;
        ConsumerRecord<String, String> primaryEvent = awaitRecord(
                kafka.cluster("primary"), PRIMARY_TOPIC, key, "APPLICATION_CREATED");
        assertNotNull(primaryEvent, "Событие APPLICATION_CREATED не найдено в primary-кластере");
        assertTrue(primaryEvent.value().contains("\"entityType\":\"APPLICATION\""));

        String eventId = extractEventId(primaryEvent.value());
        ConsumerRecord<String, String> auditEvent = awaitRecordWithValue(
                kafka.cluster("audit"), AUDIT_TOPIC, key, eventId);
        assertNotNull(auditEvent, "Событие " + eventId + " не найдено в audit-кластере");
        assertEquals(primaryEvent.value(), auditEvent.value());
    }

    @Test
    @DisplayName("Полный цикл публикует события сделки и заявки в оба кластера")
    @Story("События сделки")
    @Severity(SeverityLevel.CRITICAL)
    void fullFlowPublishesDealEvents() {
        QaForgeWorkflow.FinishedDeal finished = QaForgeWorkflow.completeFullFlow(client, "LAND",
                "Тамбовская обл., уч. 20", new BigDecimal("2500000"));

        String dealKey = "DEAL:" + finished.dealId();
        ConsumerRecord<String, String> dealCreated = awaitRecord(
                kafka.cluster("primary"), PRIMARY_TOPIC, dealKey, "DEAL_CREATED");
        assertNotNull(dealCreated, "Событие DEAL_CREATED не найдено в primary-кластере");
        assertNotNull(awaitRecord(kafka.cluster("primary"), PRIMARY_TOPIC, dealKey, "FUNDS_SENT_TO_SELLER"),
                "Событие FUNDS_SENT_TO_SELLER не найдено в primary-кластере");
        assertNotNull(awaitRecord(kafka.cluster("audit"), AUDIT_TOPIC, dealKey, "SELLER_ACCEPTED"),
                "Событие SELLER_ACCEPTED не найдено в audit-кластере");

        String applicationKey = "APPLICATION:" + finished.applicationId();
        assertNotNull(awaitRecord(kafka.cluster("primary"), PRIMARY_TOPIC, applicationKey, "FINAL_APPROVED"),
                "Событие FINAL_APPROVED не найдено в primary-кластере");
    }

    @Test
    @DisplayName("Кластеры изолированы: сообщение из primary не попадает в audit")
    @Story("Изоляция кластеров")
    @Severity(SeverityLevel.CRITICAL)
    void clustersAreIsolated() {
        String marker = "isolation-" + UUID.randomUUID();
        KafkaClient primary = kafka.cluster("primary");
        KafkaClient audit = kafka.cluster("audit");

        RecordMetadata metadata = primary.send(PRIMARY_TOPIC, "isolation:" + marker, marker);
        assertEquals(PRIMARY_TOPIC, metadata.topic());

        ConsumerRecord<String, String> primaryRecord = awaitRecordWithValue(
                primary, PRIMARY_TOPIC, "isolation:" + marker, marker);
        assertNotNull(primaryRecord, "Отправленное сообщение не найдено в primary-кластере");

        List<ConsumerRecord<String, String>> auditRecords = audit.pollLatest(
                AUDIT_TOPIC, "qaforge-audit-isolation-" + marker, 500, Duration.ofSeconds(3));
        assertFalse(auditRecords.stream().anyMatch(record -> record.value().contains(marker)),
                "Сообщение из primary-кластера не должно появляться в audit-кластере");
    }

    private ConsumerRecord<String, String> awaitRecord(KafkaClient cluster, String topic,
                                                       String key, String eventType) {
        List<ConsumerRecord<String, String>> records = cluster.pollLatest(
                topic, "qaforge-" + UUID.randomUUID(), 1000, Duration.ofSeconds(8));
        return records.stream()
                .filter(record -> key.equals(record.key()) && record.value().contains(eventType))
                .findFirst()
                .orElse(null);
    }

    private ConsumerRecord<String, String> awaitRecordWithValue(KafkaClient cluster, String topic,
                                                                String key, String valuePart) {
        List<ConsumerRecord<String, String>> records = cluster.pollLatest(
                topic, "qaforge-" + UUID.randomUUID(), 1000, Duration.ofSeconds(8));
        return records.stream()
                .filter(record -> key.equals(record.key()) && record.value().contains(valuePart))
                .findFirst()
                .orElse(null);
    }

    private String extractEventId(String json) {
        int start = json.indexOf("\"eventId\":\"");
        assertTrue(start >= 0, "В событии отсутствует eventId: " + json);
        int valueStart = start + "\"eventId\":\"".length();
        int valueEnd = json.indexOf('"', valueStart);
        return json.substring(valueStart, valueEnd);
    }
}
