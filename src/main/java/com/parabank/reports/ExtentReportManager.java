package com.parabank.reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.parabank.constants.AppConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * ExtentReportManager
 * --------------------------------------------------------------------------
 * Wraps the ExtentReports library behind a simple singleton-style API so the
 * rest of the framework (specifically Hooks) never has to know how
 * ExtentReports is configured internally — it just calls
 * getExtentReports().createTest(name) and getTest() to log steps.
 *
 * WHY ThreadLocal<ExtentTest>?
 *   Like DriverManager, if scenarios eventually run in parallel, each thread
 *   needs its OWN "current test" pointer in the report. Otherwise Thread A's
 *   step logs could bleed into Thread B's test entry in the HTML report.
 *   The single ExtentReports instance itself, however, IS shared and thread
 *   -safe by design (that's how the library is built) — only the "current
 *   test" pointer needs isolation.
 * --------------------------------------------------------------------------
 */
public final class ExtentReportManager {

    private static final Logger logger = LogManager.getLogger(ExtentReportManager.class);

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    private ExtentReportManager() {
    }

    /**
     * Lazily creates (on first call) and returns the single shared ExtentReports
     * instance for this test run.
     */
    public static synchronized ExtentReports getExtentReports() {
        if (extent == null) {
            String reportPath = AppConstants.EXTENT_REPORT_DIR + AppConstants.EXTENT_REPORT_NAME;

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
            sparkReporter.config().setTheme(Theme.DARK);
            sparkReporter.config().setDocumentTitle("ParaBank Automation Report");
            sparkReporter.config().setReportName("ParaBank BDD Test Execution Report");

            extent = new ExtentReports();
            extent.attachReporter(sparkReporter);
            extent.setSystemInfo("Application", "ParaBank");
            extent.setSystemInfo("Environment", "QA");
            extent.setSystemInfo("Framework", "Selenium + Cucumber + TestNG");

            logger.info("ExtentReports initialized. Report will be generated at: {}", reportPath);
        }
        return extent;
    }

    /**
     * Registers a new ExtentTest node for the CURRENT scenario, scoped to the
     * calling thread.
     */
    public static void createTest(String scenarioName) {
        ExtentTest test = getExtentReports().createTest(scenarioName);
        extentTest.set(test);
    }

    /**
     * Returns the current thread's active ExtentTest so step definitions/hooks
     * can log info/pass/fail entries against the right scenario node.
     */
    public static ExtentTest getTest() {
        return extentTest.get();
    }

    /**
     * Flushes the report to disk. MUST be called once at the very end of the
     * entire suite (not after every scenario) — calling flush() repeatedly is
     * harmless but wasteful, so it belongs in an @AfterSuite-style hook.
     */
    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
            logger.info("ExtentReports flushed to disk.");
        }
    }
}
