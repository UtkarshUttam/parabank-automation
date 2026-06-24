package com.parabank.hooks;

import com.parabank.reports.ExtentReportManager;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.AfterAll;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * ReportHooks
 * --------------------------------------------------------------------------
 * Cucumber's @Before/@After (in Hooks.java) run once PER SCENARIO. But
 * ExtentReports.flush() — which actually writes the HTML file to disk —
 * should only run ONCE for the entire suite; calling it after every single
 * scenario is wasteful (re-writing the whole HTML file dozens of times) and,
 * in parallel runs, can cause file-contention issues.
 *
 * Cucumber provides exactly this granularity via @BeforeAll / @AfterAll
 * (static methods, executed once per JVM/test run) — the natural home for
 * "set up the report instance" and "flush it to disk at the very end".
 * --------------------------------------------------------------------------
 */
public class ReportHooks {

    private static final Logger logger = LogManager.getLogger(ReportHooks.class);

    @BeforeAll
    public static void initReport() {
        // Touch getExtentReports() once up-front so the report file/object
        // exists before any scenario starts logging into it.
        ExtentReportManager.getExtentReports();
        logger.info("Extent report initialized for the suite.");
    }

    @AfterAll
    public static void flushReport() {
        ExtentReportManager.flush();
        logger.info("Extent report flushed — suite execution complete.");
    }
}
