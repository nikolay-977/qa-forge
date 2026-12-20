package bankforge.tests.demo;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import bankforge.base.BaseQaForgeApiTest;
import bankforge.support.QaForgeTestSupport;
import bankforge.support.QaForgeWorkflow;
import ru.qaforge.kafka.KafkaClient;
import ru.qaforge.kafka.KafkaClients;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@EnabledIfSystemProperty(named = "defect.demo", matches = "true")
@Tag("defect-demo")
@Epic("QA Forge — демонстрация дефектов")
@Feature("Kafka: вложения при падении")
class DefectDemoKafkaTest extends BaseQaForgeApiTest {

    private static final Logger log = LoggerFactory.getLogger(DefectDemoKafkaTest.class);
    private static final String PRIMARY_TOPIC = "mortgage-events";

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
    @DisplayName("ДЕМО ДЕФЕКТА Kafka: в топике не найдено сообщение APPLICATION_APPROVED")
    @Description("Намеренно падающий кейс для демонстрации вложений Allure: "
            + "проверка Kafka падает, потому что в топике mortgage-events нет сообщения "
            + "с eventType=APPLICATION_APPROVED по ключу APPLICATION:<id>; фактические "
            + "события топика попадают в лог теста.")
    @Story("События заявки")
    @Severity(SeverityLevel.CRITICAL)
    void applicationCreationShouldPublishApprovedEvent() {
        int applicationId = QaForgeWorkflow.createApplication(client, "LAND",
                "Тверская обл., демо-дефект Kafka", new BigDecimal("2100000"));

        KafkaClient primary = kafka.cluster("primary");
        String key = "APPLICATION:" + applicationId;
        List<ConsumerRecord<String, String>> records = primary.pollLatest(
                PRIMARY_TOPIC, "bankforge-defect-demo-" + applicationId, 100, Duration.ofSeconds(8));
        List<ConsumerRecord<String, String>> applicationRecords = records.stream()
                .filter(record -> key.equals(record.key()))
                .toList();
        log.info("Прочитано записей из топика '{}': {}", PRIMARY_TOPIC, records.size());
        log.info("События по ключу {}: {}", key,
                applicationRecords.stream().map(ConsumerRecord::value).toList());

        ConsumerRecord<String, String> approvedEvent = applicationRecords.stream()
                .filter(record -> record.value().contains("APPLICATION_APPROVED"))
                .findFirst()
                .orElse(null);
        assertNotNull(approvedEvent,
                "Сообщение с eventType=APPLICATION_APPROVED не найдено в топике '"
                        + PRIMARY_TOPIC + "' кластера 'primary' по ключу " + key);
    }
}
