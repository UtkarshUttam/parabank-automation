package com.parabank.utilities;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * ConfigReader
 * --------------------------------------------------------------------------
 * Loads src/test/resources/config/config.properties ONCE (eagerly, in a
 * static block) and exposes typed getters for every setting.
 *
 * DESIGN NOTE — why a static block + singleton-style class instead of
 * re-reading the file every time?
 *   File I/O is comparatively expensive and config values don't change
 *   mid-run, so we pay the read cost exactly once for the entire JVM
 *   lifecycle (i.e. once per test run), not once per scenario.
 *
 * DESIGN NOTE — command-line overrides:
 *   get() checks System.getProperty(key) FIRST, falling back to the
 *   properties file only if no system property was supplied. This is what
 *   makes `mvn test -Dbrowser=firefox -Dheadless=true` work without editing
 *   any file — CLI flags always win over the checked-in defaults.
 * --------------------------------------------------------------------------
 */
public final class ConfigReader {

    private static final Logger logger = LogManager.getLogger(ConfigReader.class);
    private static final Properties properties = new Properties();

    // Static initializer: runs exactly once when this class is first loaded by the JVM.
    static {
        String configFilePath = "src/test/resources/config/config.properties";
        try (FileInputStream fis = new FileInputStream(configFilePath)) {
            properties.load(fis);
            logger.info("Loaded configuration from {}", configFilePath);
        } catch (IOException e) {
            logger.error("Failed to load config.properties from {}", configFilePath, e);
            throw new RuntimeException("Could not read config.properties — aborting test run.", e);
        }
    }

    private ConfigReader() {
        // Static-only utility class — no instances needed.
    }

    /**
     * Core lookup: System property (CLI override) takes precedence over the
     * properties file. Falls back to an empty string if the key is missing
     * entirely from both sources (callers should treat "" as "not configured").
     */
    private static String get(String key) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isEmpty()) {
            return systemValue;
        }
        return properties.getProperty(key, "");
    }

    // ================== TYPED GETTERS ==================

    public static String getBrowser() {
        String browser = get("browser");
        return browser.isEmpty() ? "chrome" : browser;
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(get("headless"));
    }

    public static String getBaseUrl() {
        return get("baseUrl");
    }

    public static int getImplicitWait() {
        String value = get("implicitWait");
        return value.isEmpty() ? 10 : Integer.parseInt(value);
    }

    public static int getExplicitWait() {
        String value = get("explicitWait");
        return value.isEmpty() ? 15 : Integer.parseInt(value);
    }

    public static int getPageLoadTimeout() {
        String value = get("pageLoadTimeout");
        return value.isEmpty() ? 30 : Integer.parseInt(value);
    }

    public static boolean isScreenshotOnFailureOnly() {
        String value = get("screenshotOnFailureOnly");
        return value.isEmpty() || Boolean.parseBoolean(value);
    }
}
