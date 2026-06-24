package com.parabank.drivers;

import com.parabank.utilities.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

/**
 * DriverManager
 * --------------------------------------------------------------------------
 * Single point of responsibility for creating, exposing, and tearing down
 * the WebDriver instance.
 *
 * WHY ThreadLocal<WebDriver> INSTEAD OF A PLAIN STATIC FIELD?
 *   A plain `static WebDriver driver` would be SHARED across threads. The
 *   moment you try to run scenarios in parallel (e.g. <test thread-count="3">
 *   in testng.xml, or Cucumber's parallel plugin), every thread would
 *   stomp on the same driver reference and tests would randomly interact
 *   with the wrong browser window. ThreadLocal gives each test-execution
 *   thread its OWN isolated WebDriver instance, which is what makes this
 *   framework safe to scale into parallel execution later — a requirement
 *   the user explicitly asked for ("keep the framework scalable").
 *
 * WHY WebDriverManager?
 *   Before Selenium 4.6, engineers had to manually download chromedriver.exe
 *   / geckodriver matching their exact installed browser version and point
 *   to it via System.setProperty. WebDriverManager automates that lookup —
 *   it detects the installed browser version and fetches/caches the matching
 *   driver binary automatically. (Selenium 4.6+ ships "Selenium Manager"
 *   which does something similar natively, but WebDriverManager remains the
 *   industry-standard explicit choice and gives finer control, which is why
 *   it was specified in the requirements.)
 * --------------------------------------------------------------------------
 */
public final class DriverManager {

    private static final Logger logger = LogManager.getLogger(DriverManager.class);

    // Each thread gets its own WebDriver — this is what enables safe parallel execution.
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    private DriverManager() {
    }

    /**
     * Returns the current thread's WebDriver, creating one if it doesn't exist yet.
     */
    public static WebDriver getDriver() {
        if (driverThreadLocal.get() == null) {
            initializeDriver();
        }
        return driverThreadLocal.get();
    }

    /**
     * Builds a new WebDriver instance based on the 'browser' value from
     * config.properties (or its -Dbrowser CLI override), applies standard
     * timeouts, and stores it in this thread's ThreadLocal slot.
     */
    private static void initializeDriver() {
        String browser = ConfigReader.getBrowser().toLowerCase();
        boolean headless = ConfigReader.isHeadless();
        WebDriver driver;

        logger.info("Initializing WebDriver for browser: {} (headless={})", browser, headless);

        switch (browser) {
            case "firefox" -> {
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("-headless");
                }
                driver = new FirefoxDriver(options);
            }
            case "edge" -> {
                WebDriverManager.edgedriver().setup();
                EdgeOptions options = new EdgeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                }
                driver = new EdgeDriver(options);
            }
            // "chrome" is the default fallback — keeps the framework usable
            // even if config.properties has a typo or an unrecognized value.
            default -> {
                WebDriverManager.chromedriver().setup();
                ChromeOptions options = new ChromeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                }
                // Stabilizes CI runs: disables the "Chrome is being controlled by
                // automated software" infobar's side effects on window sizing.
                options.addArguments("--remote-allow-origins=*");
                options.addArguments("--start-maximized");
                driver = new ChromeDriver(options);
            }
        }

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigReader.getImplicitWait()));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getPageLoadTimeout()));
        driver.manage().window().maximize();

        driverThreadLocal.set(driver);
    }

    /**
     * Quits the current thread's WebDriver and removes it from ThreadLocal storage.
     * Removing the reference (not just calling quit()) prevents memory leaks and
     * stale-driver bugs if the same thread is reused by the test runner later.
     */
    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            driver.quit();
            driverThreadLocal.remove();
            logger.info("WebDriver session closed and removed from ThreadLocal.");
        }
    }
}
