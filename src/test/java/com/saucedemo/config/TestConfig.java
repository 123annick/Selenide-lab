package com.saucedemo.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Properties;

/**
 * Reads settings with one precedence order: system property, then environment variable,
 * then config.properties. Defaults exist only in config.properties, so they cannot drift apart.
 */
public final class TestConfig {

    private static final String FILE = "/config.properties";
    private static final List<String> SUPPORTED_BROWSERS = List.of("chrome", "firefox");
    private static final Properties FILE_VALUES = loadFile();

    private TestConfig() {
    }

    public static String baseUrl() {
        return required("selenide.baseUrl");
    }

    public static String browser() {
        String browser = required("selenide.browser").trim().toLowerCase(Locale.ROOT);
        if (!SUPPORTED_BROWSERS.contains(browser)) {
            // Falling back silently to Chrome would hide that the requested browser never ran
            throw new ConfigurationException("Unsupported browser '" + browser
                    + "'. Supported values: " + SUPPORTED_BROWSERS);
        }
        return browser;
    }

    public static boolean headless() {
        return booleanValue("selenide.headless");
    }

    public static long timeoutMillis() {
        return longValue("selenide.timeout");
    }

    public static long pageLoadTimeoutMillis() {
        return longValue("selenide.pageLoadTimeout");
    }

    public static String browserSize() {
        return required("selenide.browserSize");
    }

    /** Empty means "run a local browser"; any value is the Selenium Grid URL for RemoteWebDriver. */
    public static Optional<String> remoteUrl() {
        String value = rawValue("selenide.remote");
        return value == null || value.isBlank() ? Optional.empty() : Optional.of(value.trim());
    }

    public static String screenshotsDir() {
        return required("screenshots.dir");
    }

    private static String required(String key) {
        String value = rawValue(key);
        if (value == null || value.isBlank()) {
            throw new ConfigurationException("Missing configuration value '" + key + "'. Set it in "
                    + FILE + ", as -D" + key + "=..., or as environment variable " + envName(key));
        }
        return value.trim();
    }

    private static long longValue(String key) {
        String value = required(key);
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new ConfigurationException("'" + key + "' must be a whole number of milliseconds, but was '"
                    + value + "'", e);
        }
    }

    private static boolean booleanValue(String key) {
        String value = required(key).toLowerCase(Locale.ROOT);
        // Boolean.parseBoolean would turn a typo such as "ture" into false without telling anyone
        if (!value.equals("true") && !value.equals("false")) {
            throw new ConfigurationException("'" + key + "' must be true or false, but was '" + value + "'");
        }
        return Boolean.parseBoolean(value);
    }

    private static String rawValue(String key) {
        String fromSystem = System.getProperty(key);
        if (fromSystem != null) {
            return fromSystem;
        }
        String fromEnvironment = System.getenv(envName(key));
        if (fromEnvironment != null) {
            return fromEnvironment;
        }
        return FILE_VALUES.getProperty(key);
    }

    private static String envName(String key) {
        return key.replace('.', '_').toUpperCase(Locale.ROOT);
    }

    private static Properties loadFile() {
        try (InputStream in = TestConfig.class.getResourceAsStream(FILE)) {
            if (in == null) {
                throw new ConfigurationException(FILE + " was not found on the test classpath "
                        + "(expected at src/test/resources" + FILE + ")");
            }
            Properties properties = new Properties();
            properties.load(in);
            return properties;
        } catch (IOException e) {
            throw new ConfigurationException("Could not read " + FILE, e);
        }
    }
}
