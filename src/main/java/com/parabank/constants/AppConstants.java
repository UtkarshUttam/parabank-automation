package com.parabank.constants;

/**
 * AppConstants
 * --------------------------------------------------------------------------
 * Single source of truth for fixed, framework-wide values: URLs, timeouts,
 * and file paths.
 *
 * WHY THIS CLASS EXISTS:
 * Hardcoding strings like "https://parabank.parasoft.com/..." inside page
 * classes or step definitions means that if the URL or a timeout value ever
 * changes, you have to hunt through the entire codebase. Centralizing them
 * here means a one-line change propagates everywhere.
 *
 * This class is intentionally NOT meant to hold environment-specific values
 * (browser, base URL overrides, credentials) — those belong in
 * config.properties and are read via ConfigReader. AppConstants holds values
 * that are TRUE CONSTANTS regardless of environment (e.g. default timeouts,
 * relative file paths).
 * --------------------------------------------------------------------------
 */
public final class AppConstants {

    // Private constructor prevents instantiation — this is a static-only utility class.
    private AppConstants() {
    }

    // ================== APPLICATION URLS ==================
    public static final String BASE_URL = "https://parabank.parasoft.com/parabank/index.htm";

    // ================== TIMEOUTS (in seconds) ==================
    public static final int IMPLICIT_WAIT_SECONDS = 10;
    public static final int EXPLICIT_WAIT_SECONDS = 15;
    public static final int PAGE_LOAD_TIMEOUT_SECONDS = 30;

    // ================== FILE PATHS ==================
    public static final String CONFIG_FILE_PATH = "src/test/resources/config/config.properties";
    public static final String SCREENSHOT_DIR = "screenshots/";
    public static final String EXTENT_REPORT_DIR = "reports/";
    public static final String EXTENT_REPORT_NAME = "ParaBank_Automation_Report.html";

    // ================== TEST DATA FILE ==================
    public static final String TEST_DATA_FILE_PATH = "src/test/resources/testdata/testdata.properties";
}
