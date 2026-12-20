package ru.playwright.factory.db;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.playwright.factory.config.TestConfigProvider;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("QA Platform")
@Feature("Database")
class DatabaseClientsTest {

    @Test
    @DisplayName("DatabaseClients работает с несколькими БД независимо")
    void worksWithMultipleDatabases() {
        DatabaseClients databases = DatabaseClients.fromProperties(TestConfigProvider.allProperties());
        try {
            assertEquals(Set.of("primary", "analytics"), databases.databaseNames());
            DatabaseClient primary = databases.database("primary");
            DatabaseClient analytics = databases.database("analytics");
            assertEquals("primary", primary.databaseName());
            assertEquals("analytics", analytics.databaseName());
            assertTrue(primary.config().jdbcUrl().contains("qa_platform_primary"));
            assertTrue(analytics.config().jdbcUrl().contains("qa_platform_analytics"));

            String table = "items_" + System.currentTimeMillis();
            primary.update("CREATE TABLE " + table + " (id INT PRIMARY KEY, name VARCHAR(100))");
            analytics.update("CREATE TABLE " + table + " (id INT PRIMARY KEY, name VARCHAR(100))");

            assertEquals(1, primary.update(
                    "INSERT INTO " + table + " (id, name) VALUES (:id, :name)",
                    Map.of("id", 1, "name", "primary-value")));
            assertEquals(1, analytics.update(
                    "INSERT INTO " + table + " (id, name) VALUES (:id, :name)",
                    Map.of("id", 1, "name", "analytics-value")));

            List<Map<String, Object>> primaryRows = primary.query(
                    "SELECT name FROM " + table + " WHERE id = :id", Map.of("id", 1));
            List<Map<String, Object>> analyticsRows = analytics.query(
                    "SELECT name FROM " + table + " WHERE id = :id", Map.of("id", 1));

            assertEquals(1, primaryRows.size());
            assertEquals(1, analyticsRows.size());
            assertEquals("primary-value", primaryRows.get(0).values().iterator().next());
            assertEquals("analytics-value", analyticsRows.get(0).values().iterator().next());
        } finally {
            databases.close();
        }
    }

    @Test
    @DisplayName("DatabaseClients поддерживает пользовательские БД и транзакции")
    void supportsCustomDatabasesAndTransactions() {
        Map<String, DatabaseConfig> configs = Map.of(
                "first", DatabaseConfig.builder("first")
                        .jdbcUrl("jdbc:h2:mem:custom_first_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1")
                        .username("sa")
                        .driverClassName("org.h2.Driver")
                        .build(),
                "second", DatabaseConfig.builder("second")
                        .jdbcUrl("jdbc:h2:mem:custom_second_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1")
                        .username("sa")
                        .driverClassName("org.h2.Driver")
                        .build());

        DatabaseClients databases = DatabaseClients.fromConfigs(configs);
        try {
            assertEquals(Set.of("first", "second"), databases.databaseNames());
            DatabaseClient first = databases.db("first");
            DatabaseClient second = databases.database("second");
            first.update("CREATE TABLE notes (id INT PRIMARY KEY, text VARCHAR(100))");
            second.update("CREATE TABLE notes (id INT PRIMARY KEY, text VARCHAR(100))");
            first.update("INSERT INTO notes (id, text) VALUES (:id, :text)",
                    Map.of("id", 1, "text", "first-note"));
            second.update("INSERT INTO notes (id, text) VALUES (:id, :text)",
                    Map.of("id", 1, "text", "second-note"));

            String firstText = first.inTransaction(handle -> handle
                    .createQuery("SELECT text FROM notes WHERE id = :id")
                    .bindMap(Map.of("id", 1))
                    .mapToMap()
                    .one()
                    .values().iterator().next().toString());
            String secondText = second.inTransaction(handle -> handle
                    .createQuery("SELECT text FROM notes WHERE id = :id")
                    .bindMap(Map.of("id", 1))
                    .mapToMap()
                    .one()
                    .values().iterator().next().toString());

            assertEquals("first-note", firstText);
            assertEquals("second-note", secondText);
        } finally {
            databases.close();
        }
    }

    @Test
    @DisplayName("DatabaseClients сообщает о неизвестной БД со списком доступных")
    void unknownDatabaseFailsWithAvailableList() {
        Map<String, String> properties = Map.of(
                "db.databases", "primary,secondary",
                "db.primary.url", "jdbc:h2:mem:primary_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1",
                "db.primary.username", "sa",
                "db.secondary.url", "jdbc:h2:mem:secondary_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1",
                "db.secondary.username", "sa");
        DatabaseClients databases = DatabaseClients.fromProperties(properties);
        try {
            IllegalArgumentException error = assertThrows(
                    IllegalArgumentException.class, () -> databases.database("missing"));
            assertTrue(error.getMessage().contains("primary"));
            assertTrue(error.getMessage().contains("secondary"));
        } finally {
            databases.close();
        }
    }

    @Test
    @DisplayName("DatabaseConfig требует URL и список БД")
    void validatesConfiguration() {
        assertThrows(IllegalArgumentException.class, () -> DatabaseConfig.builder("broken").build());
        assertThrows(IllegalArgumentException.class, () -> DatabaseClients.fromProperties(Map.of()));
        assertThrows(IllegalArgumentException.class,
                () -> DatabaseClients.fromProperties(Map.of("db.databases", "primary")));
    }
}
