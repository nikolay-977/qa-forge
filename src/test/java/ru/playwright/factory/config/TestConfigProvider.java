package ru.playwright.factory.config;

import org.aeonbits.owner.ConfigFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

public final class TestConfigProvider {

    private static final Logger log = LoggerFactory.getLogger(TestConfigProvider.class);
    private static final Set<String> SUPPORTED_STANDS = Set.of("test", "preprod");
    private static final Properties PROPERTIES = loadProperties();
    private static final TestConfig CONFIG = createConfig();

    private TestConfigProvider() {
    }

    public static TestConfig get() {
        return CONFIG;
    }

    public static Map<String, String> allProperties() {
        Map<String, String> result = new LinkedHashMap<>();
        for (String name : PROPERTIES.stringPropertyNames()) {
            result.put(name, PROPERTIES.getProperty(name));
        }
        return Collections.unmodifiableMap(result);
    }

    private static TestConfig createConfig() {
        TestConfig config = ConfigFactory.create(TestConfig.class, PROPERTIES);
        log.info("Загружен конфиг стенда '{}': browser={}, viewport={}x{}, video={}, trace={}",
                config.stand(), config.browser(), config.viewportWidth(), config.viewportHeight(),
                config.videoEnabled(), config.traceEnabled());
        return config;
    }

    private static Properties loadProperties() {
        String stand = System.getProperty("stand", System.getProperty("env", "test"))
                .trim()
                .toLowerCase(Locale.ROOT);
        if (!SUPPORTED_STANDS.contains(stand)) {
            throw new IllegalArgumentException(
                    "Неподдерживаемый стенд '" + stand + "'. Доступны: " + SUPPORTED_STANDS);
        }

        Properties properties = new Properties();
        loadResource("config/common.properties", properties);
        loadResource("config/" + stand + ".properties", properties);
        properties.putAll(System.getProperties());
        properties.setProperty("stand", stand);

        return properties;
    }

    private static void loadResource(String resource, Properties target) {
        try (InputStream stream = TestConfigProvider.class.getClassLoader().getResourceAsStream(resource)) {
            if (stream == null) {
                throw new IllegalStateException("Не найден конфигурационный файл: " + resource);
            }
            Properties current = new Properties();
            current.load(stream);
            target.putAll(current);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать конфигурационный файл: " + resource, e);
        }
    }
}
