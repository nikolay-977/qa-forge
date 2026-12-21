package bankforge.tests.db;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import bankforge.base.BaseQaForgeApiTest;
import bankforge.support.QaForgeTestSupport;
import bankforge.support.QaForgeWorkflow;
import ru.qaforge.db.DatabaseClient;
import ru.qaforge.db.DatabaseClients;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("QA Forge PostgreSQL")
@Feature("Три базы данных ипотечной платформы")
class QaForgeDatabaseTest extends BaseQaForgeApiTest {

    private DatabaseClients databases;

    @BeforeEach
    void setUpDatabases() {
        QaForgeTestSupport.assumePostgresAvailable();
        databases = DatabaseClients.fromProperties(QaForgeTestSupport.databaseProperties());
    }

    @AfterEach
    void tearDownDatabases() {
        if (databases != null) {
            databases.close();
        }
    }

    @Test
    @DisplayName("Три БД содержат свои таблицы и справочные данные")
    @Story("Схема и справочники БД")
    @Severity(SeverityLevel.BLOCKER)
    void databasesHaveOwnSchemaAndSeedData() {
        assertEquals(Set.of("buyer", "seller", "manager"), databases.databaseNames());

        assertTrue(tableExists(databases.database("buyer"), "applications"));
        assertFalse(tableExists(databases.database("buyer"), "deals"));
        assertTrue(tableExists(databases.database("seller"), "deals"));
        assertFalse(tableExists(databases.database("seller"), "applications"));
        assertTrue(tableExists(databases.database("manager"), "credit_approvals"));
        assertFalse(tableExists(databases.database("manager"), "applications"));

        assertEquals(1, count(databases.database("buyer"), "SELECT COUNT(*) AS cnt FROM buyers WHERE id = 1"));
        assertEquals(1, count(databases.database("seller"), "SELECT COUNT(*) AS cnt FROM sellers WHERE id = 1"));
        assertEquals(1, count(databases.database("manager"), "SELECT COUNT(*) AS cnt FROM managers WHERE id = 1"));
    }

    @Test
    @DisplayName("Создание заявки сохраняется в БД покупателя и аудит в БД менеджера")
    @Story("Запись заявки")
    @Severity(SeverityLevel.BLOCKER)
    void applicationStoredInBuyerDatabase() {
        int applicationId = QaForgeWorkflow.createApplication(client, "APARTMENT",
                "г. Москва, ул. Базовая, д. 21", new BigDecimal("4500000"));

        DatabaseClient buyerDb = databases.database("buyer");
        List<Map<String, Object>> rows = buyerDb.query(
                "SELECT status, property_type, requested_amount FROM applications WHERE id = :id",
                Map.of("id", applicationId));
        assertEquals(1, rows.size());
        assertEquals("SUBMITTED", rows.get(0).get("status"));
        assertEquals("APARTMENT", rows.get(0).get("property_type"));
        assertEquals(0, new BigDecimal("4500000")
                .compareTo(new BigDecimal(rows.get(0).get("requested_amount").toString())));

        assertEquals(1, count(databases.database("manager"), """
                SELECT COUNT(*) AS cnt FROM audit_events
                WHERE entity_type = 'APPLICATION' AND entity_id = :id AND event_type = 'APPLICATION_CREATED'
                """, Map.of("id", applicationId)));
    }

    @Test
    @DisplayName("Документы, требования и одобрения распределяются по трём БД")
    @Story("Запись документов и согласований")
    @Severity(SeverityLevel.CRITICAL)
    void documentsAndApprovalsStoredAcrossDatabases() {
        int applicationId = QaForgeWorkflow.createFinalApprovedApplication(client, "LAND",
                "Брянская обл., уч. 22", new BigDecimal("3200000"));

        DatabaseClient buyerDb = databases.database("buyer");
        DatabaseClient managerDb = databases.database("manager");

        assertEquals(5, count(buyerDb,
                "SELECT COUNT(*) AS cnt FROM documents WHERE application_id = :id",
                Map.of("id", applicationId)));
        assertEquals(5, count(managerDb,
                "SELECT COUNT(*) AS cnt FROM document_requirements WHERE application_id = :id",
                Map.of("id", applicationId)));
        assertEquals(2, count(managerDb,
                "SELECT COUNT(*) AS cnt FROM credit_approvals WHERE application_id = :id AND decision = 'APPROVED'",
                Map.of("id", applicationId)));
        assertEquals(1, count(managerDb,
                "SELECT COUNT(*) AS cnt FROM credit_approvals WHERE application_id = :id AND approval_type = 'FINAL'",
                Map.of("id", applicationId)));

        List<Map<String, Object>> application = buyerDb.query(
                "SELECT status, manager_comment FROM applications WHERE id = :id",
                Map.of("id", applicationId));
        assertEquals("FINAL_APPROVED", application.get(0).get("status"));
    }

    @Test
    @DisplayName("Полный цикл создаёт сделку, объект и события в БД продавца")
    @Story("Запись сделки")
    @Severity(SeverityLevel.BLOCKER)
    void fullFlowStoredInSellerDatabase() {
        QaForgeWorkflow.FinishedDeal finished = QaForgeWorkflow.completeFullFlow(client, "HOUSE_CONSTRUCTION",
                "Орловская обл., участок 23", new BigDecimal("5200000"));

        DatabaseClient sellerDb = databases.database("seller");
        DatabaseClient buyerDb = databases.database("buyer");

        List<Map<String, Object>> deals = sellerDb.query(
                "SELECT status, seller_id, application_id FROM deals WHERE id = :id",
                Map.of("id", finished.dealId()));
        assertEquals(1, deals.size());
        assertEquals("COMPLETED", deals.get(0).get("status"));
        assertEquals("HOUSE_CONSTRUCTION", sellerDb.query(
                "SELECT p.property_type FROM properties p JOIN deals d ON d.property_id = p.id WHERE d.id = :id",
                Map.of("id", finished.dealId())).get(0).get("property_type"));

        assertTrue(count(sellerDb,
                "SELECT COUNT(*) AS cnt FROM deal_events WHERE deal_id = :id",
                Map.of("id", finished.dealId())) >= 5);

        assertEquals("COMPLETED", buyerDb.query(
                "SELECT status FROM applications WHERE id = :id",
                Map.of("id", finished.applicationId())).get(0).get("status"));
    }

    @Test
    @DisplayName("Документы продавца хранятся в БД продавца, учётные записи ролей заполнены")
    @Story("Ролевая модель и документы продавца")
    @Severity(SeverityLevel.CRITICAL)
    void sellerDocumentsAndRolesSeeded() {
        int applicationId = QaForgeWorkflow.createFinalApprovedApplication(client, "APARTMENT",
                "г. Москва, ул. БД-документов, д. 2", new BigDecimal("5000000"));
        long dealId = QaForgeWorkflow.createDealForApplication(client, applicationId,
                new BigDecimal("5000000"));
        client.uploadSellerDocument(dealId, "EGRN", "egrn-seller.pdf", "seller-doc-content")
                .assertStatus(200);

        DatabaseClient sellerDb = databases.database("seller");
        assertEquals(1, count(sellerDb,
                "SELECT COUNT(*) AS cnt FROM seller_documents WHERE deal_id = :id AND doc_type = 'EGRN'",
                Map.of("id", dealId)));
        assertEquals(1, count(databases.database("buyer"),
                "SELECT COUNT(*) AS cnt FROM buyers WHERE username = :username AND password = :password",
                Map.of("username", config.buyerUsername(), "password", config.buyerPassword())));
        assertEquals(1, count(sellerDb,
                "SELECT COUNT(*) AS cnt FROM sellers WHERE username = :username AND password = :password",
                Map.of("username", config.sellerUsername(), "password", config.sellerPassword())));
        assertEquals(1, count(databases.database("manager"),
                "SELECT COUNT(*) AS cnt FROM managers WHERE username = :username AND password = :password",
                Map.of("username", config.managerUsername(), "password", config.managerPassword())));
    }

    private boolean tableExists(DatabaseClient database, String tableName) {
        List<Map<String, Object>> rows = database.query(
                "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public' AND table_name = :name",
                Map.of("name", tableName));
        return !rows.isEmpty();
    }

    private int count(DatabaseClient database, String sql) {
        List<Map<String, Object>> rows = database.query(sql);
        return ((Number) rows.get(0).values().iterator().next()).intValue();
    }

    private int count(DatabaseClient database, String sql, Map<String, ?> params) {
        List<Map<String, Object>> rows = database.query(sql, params);
        return ((Number) rows.get(0).values().iterator().next()).intValue();
    }
}
