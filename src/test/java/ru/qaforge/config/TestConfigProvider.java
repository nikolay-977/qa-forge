package ru.qaforge.config;

import org.aeonbits.owner.ConfigFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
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
        loadEnvFile(properties);
        properties.putAll(System.getProperties());
        properties.setProperty("stand", stand);

        return properties;
    }

    private static void loadEnvFile(Properties target) {
        Path envPath = resolveEnvPath();
        if (envPath == null) {
            log.warn("Файл .env не найден (ожидается ./.env или -Denv.file=<path>)");
            return;
        }
        try {
            List<String> lines = Files.readAllLines(envPath, StandardCharsets.UTF_8);
            int loaded = 0;
            for (String rawLine : lines) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                if (line.startsWith("export ")) {
                    line = line.substring("export ".length()).trim();
                }
                int equalsIndex = line.indexOf('=');
                if (equalsIndex <= 0) {
                    continue;
                }
                String key = line.substring(0, equalsIndex).trim();
                String value = line.substring(equalsIndex + 1).trim();
                if (value.length() >= 2
                        && ((value.startsWith("\"") && value.endsWith("\""))
                        || (value.startsWith("'") && value.endsWith("'")))) {
                    value = value.substring(1, value.length() - 1);
                }
                target.setProperty(toPropertyName(key), value);
                loaded++;
            }
            log.info("Загружено секретов из {}: {} ключей", envPath, loaded);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать файл .env: " + envPath, e);
        }
    }

    private static String toPropertyName(String envKey) {
        if (envKey.contains(".")) {
            return envKey;
        }
        return envKey.toLowerCase(Locale.ROOT).replace('_', '.');
    }

    private static Path resolveEnvPath() {
        String explicit = System.getProperty("env.file", System.getenv("ENV_FILE"));
        if (explicit != null && !explicit.isBlank()) {
            Path path = Path.of(explicit).toAbsolutePath().normalize();
            return Files.isRegularFile(path) ? path : null;
        }
        Path[] candidates = {
                Path.of(".env").toAbsolutePath().normalize(),
                Path.of("qa-platform", ".env").toAbsolutePath().normalize()
        };
        for (Path candidate : candidates) {
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        return null;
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
