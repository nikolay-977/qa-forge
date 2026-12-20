package ru.playwright.factory.db;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DatabaseConfig {

    private final String name;
    private final String jdbcUrl;
    private final String username;
    private final String password;
    private final String driverClassName;

    private DatabaseConfig(String name, String jdbcUrl, String username, String password,
                           String driverClassName) {
        this.name = name;
        this.jdbcUrl = jdbcUrl;
        this.username = username;
        this.password = password;
        this.driverClassName = driverClassName;
    }

    public static Builder builder(String name) {
        return new Builder(name);
    }

    public static Map<String, DatabaseConfig> fromProperties(Map<String, String> properties) {
        String rawDatabases = properties.get("db.databases");
        if (rawDatabases == null || rawDatabases.isBlank()) {
            throw new IllegalArgumentException("Не задан список БД: db.databases");
        }
        Map<String, DatabaseConfig> configs = new LinkedHashMap<>();
        for (String rawName : rawDatabases.split(",")) {
            String databaseName = rawName.trim();
            if (databaseName.isEmpty()) {
                continue;
            }
            String prefix = "db." + databaseName + ".";
            String url = properties.get(prefix + "url");
            if (url == null || url.isBlank()) {
                throw new IllegalArgumentException(
                        "Для БД '" + databaseName + "' не задан URL (" + prefix + "url)");
            }
            String username = properties.getOrDefault(prefix + "username", "");
            String password = properties.getOrDefault(prefix + "password", "");
            String driver = properties.get(prefix + "driver");
            configs.put(databaseName, new DatabaseConfig(databaseName, url, username, password, driver));
        }
        if (configs.isEmpty()) {
            throw new IllegalArgumentException("Не настроена ни одна БД");
        }
        return Collections.unmodifiableMap(configs);
    }

    public String name() {
        return name;
    }

    public String jdbcUrl() {
        return jdbcUrl;
    }

    public String username() {
        return username;
    }

    public String password() {
        return password;
    }

    public String driverClassName() {
        return driverClassName;
    }

    public static final class Builder {

        private final String name;
        private String jdbcUrl;
        private String username = "";
        private String password = "";
        private String driverClassName;

        private Builder(String name) {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Имя БД не должно быть пустым");
            }
            this.name = name;
        }

        public Builder jdbcUrl(String jdbcUrl) {
            this.jdbcUrl = jdbcUrl;
            return this;
        }

        public Builder username(String username) {
            this.username = username == null ? "" : username;
            return this;
        }

        public Builder password(String password) {
            this.password = password == null ? "" : password;
            return this;
        }

        public Builder driverClassName(String driverClassName) {
            this.driverClassName = driverClassName;
            return this;
        }

        public DatabaseConfig build() {
            if (jdbcUrl == null || jdbcUrl.isBlank()) {
                throw new IllegalArgumentException("Для БД '" + name + "' не задан JDBC URL");
            }
            return new DatabaseConfig(name, jdbcUrl, username, password, driverClassName);
        }
    }
}
