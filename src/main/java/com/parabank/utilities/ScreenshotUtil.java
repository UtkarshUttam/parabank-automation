package com.parabank.utilities;

import com.parabank.constants.AppConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

/**
 * ScreenshotUtil
 * --------------------------------------------------------------------------
 * Captures a screenshot of the current browser state and saves it under
 * /screenshots, returning the path so callers (Hooks, ExtentReportManager)
 * can embed/attach it.
 *
 * WHY A SEPARATE UTILITY CLASS instead of inlining this in Hooks?
 *   Screenshot capture is a cross-cutting concern: step definitions might
 *   also want to capture a screenshot mid-scenario for debugging, not just
 *   on failure. Keeping it standalone means any class can call
 *   ScreenshotUtil.capture(driver, name) without depending on Hooks.
 * --------------------------------------------------------------------------
 */
public final class ScreenshotUtil {

    private static final Logger logger = LogManager.getLogger(ScreenshotUtil.class);

    private ScreenshotUtil() {
    }

    /**
     * Takes a screenshot and writes it to screenshots/{testName}_{timestamp}.png
     *
     * @param driver   the active WebDriver instance to capture from
     * @param testName a human-readable identifier (usually the scenario name)
     * @return the absolute file path of the saved screenshot, or null if capture failed
     */
    public static String capture(WebDriver driver, String testName) {
        try {
            Path dir = Paths.get(AppConstants.SCREENSHOT_DIR);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            // Sanitize scenario name so it's safe as a filename (spaces/special chars cause issues on some OSes)
            String safeName = testName.replaceAll("[^a-zA-Z0-9-_]", "_");
            String fileName = safeName + "_" + timestamp + ".png";
            Path destination = dir.resolve(fileName);

            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(srcFile.toPath(), destination);

            logger.info("Screenshot captured: {}", destination.toAbsolutePath());
            return destination.toAbsolutePath().toString();

        } catch (IOException e) {
            logger.error("Failed to capture screenshot for '{}'", testName, e);
            return null;
        }
    }
}
