package com.parabank.hooks;

import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.parabank.drivers.DriverManager;
import com.parabank.reports.ExtentReportManager;
import com.parabank.utilities.ScreenshotUtil;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

/**
 * Hooks
 * --------------------------------------------------------------------------
 * Cucumber lifecycle hooks that wrap EVERY scenario, regardless of which
 * feature file it lives in. This is the glue layer that ties together
 * DriverManager (browser lifecycle), ExtentReportManager (reporting), and
 * ScreenshotUtil (failure evidence) — none of which step definitions need
 * to manage themselves.
 *
 * EXECUTION ORDER PER SCENARIO:
 *   @Before  -> runs first: starts browser, creates an ExtentTest node
 *   (scenario steps execute via step definitions)
 *   @After   -> runs last: captures a screenshot ONLY if the scenario
 *               failed, logs pass/fail status to the report, quits browser
 * --------------------------------------------------------------------------
 */
public class Hooks {

    private static final Logger logger = LogManager.getLogger(Hooks.class);

    @Before
    public void setUp(Scenario scenario) {
        logger.info("===== STARTING SCENARIO: {} =====", scenario.getName());
        ExtentReportManager.createTest(scenario.getName());
        // Calling getDriver() here proactively launches the browser at the
        // start of every scenario, rather than lazily on first page interaction —
        // this keeps "scenario start" and "browser launch" timestamps aligned
        // in the logs, which makes debugging timing issues much easier.
        DriverManager.getDriver();
    }

    @After
    public void tearDown(Scenario scenario) {
        WebDriver driver = DriverManager.getDriver();

        if (scenario.isFailed()) {
            logger.error("Scenario FAILED: {}", scenario.getName());

            // Attach screenshot to the Cucumber report (visible in some HTML
            // formatter output) AND to ExtentReports for the unified report.
            String screenshotPath = ScreenshotUtil.capture(driver, scenario.getName());

            byte[] screenshotBytes = ((org.openqa.selenium.TakesScreenshot) driver)
                    .getScreenshotAs(org.openqa.selenium.OutputType.BYTES);
            scenario.attach(screenshotBytes, "image/png", scenario.getName());

            if (screenshotPath != null) {
                ExtentReportManager.getTest()
                        .fail("Scenario failed.",
                                MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
            } else {
                ExtentReportManager.getTest().fail("Scenario failed (screenshot capture also failed).");
            }
        } else {
            logger.info("Scenario PASSED: {}", scenario.getName());
            ExtentReportManager.getTest().log(Status.PASS, "Scenario completed successfully.");
        }

        logger.info("===== ENDING SCENARIO: {} =====", scenario.getName());
        DriverManager.quitDriver();
    }
}
