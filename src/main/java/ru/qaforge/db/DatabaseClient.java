package ru.qaforge.db;

import io.qameta.allure.Step;
import org.jdbi.v3.core.Handle;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.mapper.RowMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

public final class DatabaseClient implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(DatabaseClient.class);

    private final DatabaseConfig config;
    private final Jdbi jdbi;
    private final List<String> queries = new CopyOnWriteArrayList<>();

    public DatabaseClient(DatabaseConfig config) {
        this.config = config;
        loadDriver(config);
        this.jdbi = Jdbi.create(config.jdbcUrl(), config.username(), config.password());
        log.debug("Создаю JDBI-клиент для БД '{}': {}", config.name(), config.jdbcUrl());
    }

    public DatabaseConfig config() {
        return config;
    }

    public String databaseName() {
        return config.name();
    }

    public Jdbi jdbi() {
        return jdbi;
    }

    public List<String> queries() {
        return List.copyOf(queries);
    }

    private void recordQuery(String sql, Map<String, ?> params) {
        String entry = "БД '" + config.name() + "': " + sql;
        if (params != null && !params.isEmpty()) {
            entry += System.lineSeparator() + "params: " + maskParams(params);
        }
        queries.add(entry);
    }

    private Map<String, Object> maskParams(Map<String, ?> params) {
        java.util.Map<String, Object> masked = new java.util.LinkedHashMap<>();
        params.forEach((key, value) -> {
            String normalized = key == null ? "" : key.toLowerCase();
            boolean secret = normalized.contains("password") || normalized.contains("token")
                    || normalized.contains("secret");
            masked.put(key, secret ? "***" : value);
        });
        return masked;
    }

    @Step("Выполняю SQL-обновление: {0}")
    public int update(String sql) {
        recordQuery(sql, null);
        try (Handle handle = jdbi.open()) {
            int updated = handle.createUpdate(sql).execute();
            log.debug("БД '{}': обновлено строк {} запросом '{}'", config.name(), updated, sql);
            return updated;
        }
    }

    @Step("Выполняю SQL-обновление с параметрами: {0}")
    public int update(String sql, Map<String, ?> params) {
        recordQuery(sql, params);
        try (Handle handle = jdbi.open()) {
            int updated = handle.createUpdate(sql).bindMap(params == null ? Map.of() : params).execute();
            log.debug("БД '{}': обновлено строк {} запросом '{}'", config.name(), updated, sql);
            return updated;
        }
    }

    @Step("Выполняю SQL-запрос: {0}")
    public List<Map<String, Object>> query(String sql) {
        recordQuery(sql, null);
        try (Handle handle = jdbi.open()) {
            List<Map<String, Object>> rows = handle.createQuery(sql).mapToMap().list();
            log.debug("БД '{}': получено строк {} запросом '{}'", config.name(), rows.size(), sql);
            return rows;
        }
    }

    @Step("Выполняю SQL-запрос с параметрами: {0}")
    public List<Map<String, Object>> query(String sql, Map<String, ?> params) {
        recordQuery(sql, params);
        try (Handle handle = jdbi.open()) {
            List<Map<String, Object>> rows = handle.createQuery(sql)
                    .bindMap(params == null ? Map.of() : params)
                    .mapToMap()
                    .list();
            log.debug("БД '{}': получено строк {} запросом '{}'", config.name(), rows.size(), sql);
            return rows;
        }
    }

    @Step("Выполняю SQL-запрос и мапплю в заданный тип: {0}")
    public <T> Optional<T> queryOne(String sql, Map<String, ?> params, RowMapper<T> mapper) {
        recordQuery(sql, params);
        try (Handle handle = jdbi.open()) {
            return handle.createQuery(sql)
                    .bindMap(params == null ? Map.of() : params)
                    .map(mapper)
                    .findOne();
        }
    }

    @Step("Выполняю действие в транзакции на БД")
    public <T> T inTransaction(Function<Handle, T> action) {
        try (Handle handle = jdbi.open()) {
            return handle.inTransaction(transactionHandle -> action.apply(transactionHandle));
        }
    }

    private void loadDriver(DatabaseConfig databaseConfig) {
        String driver = databaseConfig.driverClassName();
        if (driver == null || driver.isBlank()) {
            return;
        }
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new DatabaseClientException(
                    "Не найден JDBC-драйвер '" + driver + "' для БД '" + databaseConfig.name() + "'", e);
        }
    }

    @Override
    @Step("Закрываю JDBI-клиент")
    public void close() {
        log.debug("JDBI-клиент БД '{}' закрыт", config.name());
    }
}
