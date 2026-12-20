package ru.qaforge.db;

import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class DatabaseClients implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(DatabaseClients.class);

    private final Map<String, DatabaseClient> clients;

    private DatabaseClients(Map<String, DatabaseClient> clients) {
        this.clients = Collections.unmodifiableMap(clients);
    }

    public static DatabaseClients fromProperties(Map<String, String> properties) {
        return fromConfigs(DatabaseConfig.fromProperties(properties));
    }

    public static DatabaseClients fromConfigs(Map<String, DatabaseConfig> configs) {
        if (configs == null || configs.isEmpty()) {
            throw new IllegalArgumentException("Не задано ни одной конфигурации БД");
        }
        Map<String, DatabaseClient> clients = new LinkedHashMap<>();
        configs.forEach((name, config) -> clients.put(name, new DatabaseClient(config)));
        log.debug("Создан менеджер БД: {}", clients.keySet());
        return new DatabaseClients(clients);
    }

    @Step("Получаю JDBI-клиент БД '{0}'")
    public DatabaseClient database(String name) {
        DatabaseClient client = clients.get(name);
        if (client == null) {
            throw new IllegalArgumentException(
                    "БД '" + name + "' не настроена. Доступны: " + clients.keySet());
        }
        return client;
    }

    public DatabaseClient db(String name) {
        return database(name);
    }

    public Set<String> databaseNames() {
        return clients.keySet();
    }

    public List<String> queries() {
        List<String> result = new ArrayList<>();
        clients.values().forEach(client -> result.addAll(client.queries()));
        return List.copyOf(result);
    }

    @Override
    @Step("Закрываю все JDBI-клиенты")
    public void close() {
        clients.values().forEach(DatabaseClient::close);
    }
}
