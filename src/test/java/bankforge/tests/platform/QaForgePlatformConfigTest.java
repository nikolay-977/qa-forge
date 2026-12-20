package bankforge.tests.platform;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import bankforge.support.QaForgeTestSupport;
import ru.qaforge.db.DatabaseClients;
import ru.qaforge.kafka.KafkaClients;
import ru.qaforge.kafka.KafkaClusterConfig;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Epic("QA Forge")
@Feature("Конфигурация qa-platform для qa-forge")
class QaForgePlatformConfigTest {

    @Test
    @DisplayName("KafkaClients видит два кластера qa-forge: primary и audit")
    @Story("Конфигурация Kafka")
    @Severity(SeverityLevel.CRITICAL)
    void kafkaClustersConfigured() {
        KafkaClients clients = KafkaClients.fromProperties(QaForgeTestSupport.kafkaProperties());
        try {
            assertEquals(Set.of("primary", "audit"), clients.clusterNames());
            KafkaClusterConfig primary = clients.cluster("primary").config();
            KafkaClusterConfig audit = clients.cluster("audit").config();
            assertEquals("localhost:19092", primary.bootstrapServers());
            assertEquals("localhost:19094", audit.bootstrapServers());
            assertEquals("qaforge-primary", primary.properties().get("client.id"));
            assertEquals("qaforge-audit", audit.properties().get("client.id"));
        } finally {
            clients.close();
        }
    }

    @Test
    @DisplayName("DatabaseClients видит три БД qa-forge: buyer, seller, manager")
    @Story("Конфигурация PostgreSQL")
    @Severity(SeverityLevel.CRITICAL)
    void databasesConfigured() {
        DatabaseClients databases = DatabaseClients.fromProperties(QaForgeTestSupport.databaseProperties());
        try {
            assertEquals(Set.of("buyer", "seller", "manager"), databases.databaseNames());
            assertEquals("mortgage_buyer", databases.database("buyer").config().jdbcUrl().replaceAll(".*/", ""));
            assertEquals("mortgage_seller", databases.database("seller").config().jdbcUrl().replaceAll(".*/", ""));
            assertEquals("mortgage_manager", databases.database("manager").config().jdbcUrl().replaceAll(".*/", ""));
        } finally {
            databases.close();
        }
    }
}
