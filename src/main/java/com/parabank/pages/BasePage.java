package com.parabank.pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * BasePage
 * --------------------------------------------------------------------------
 * Parent class for EVERY Page Object (LoginPage, TransferFundsPage, future
 * pages like RegisterPage, AccountsOverviewPage, etc.).
 *
 * WHY A BASE PAGE AT ALL?
 *   Without it, every page class would re-implement its own "wait then
 *   click" / "wait then type" logic, leading to copy-pasted Selenium
 *   boilerplate scattered across dozens of files. BasePage centralizes the
 *   common, defensive interaction patterns (explicit waits before every
 *   action) so individual page classes can stay declarative and short —
 *   they just say WHAT to interact with, not HOW to wait/click safely.
 *
 * This is the textbook Page Object Model "base class" layer: it knows
 * nothing about ParaBank specifically. It only knows generic Selenium
 * interaction patterns. That's what makes it reusable for ANY future page
 * class added to this framework.
 * --------------------------------------------------------------------------
 */
public abstract class BasePage {

    private static final Logger logger = LogManager.getLogger(BasePage.class);

    protected WebDriver driver;
    protected WebDriverWait wait;

    /**
     * Every subclass constructor passes its driver instance up here. This is
     * the standard POM constructor pattern — the page receives the driver
     * rather than creating its own, keeping driver lifecycle management
     * solely DriverManager's responsibility.
     */
    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ================== REUSABLE, WAIT-SAFE ACTIONS ==================

    /**
     * Waits for an element to be visible, then clicks it.
     * Using explicit wait here (rather than relying solely on implicit wait)
     * guards against the most common flaky-test cause: clicking an element
     * that exists in the DOM but isn't yet interactable/visible.
     */
    protected void click(By locator) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        element.click();
        logger.debug("Clicked element: {}", locator);
    }

    /**
     * Waits for an element to be visible, clears any pre-filled value, then types text.
     */
    protected void type(By locator, String text) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        element.clear();
        element.sendKeys(text);
        logger.debug("Typed '{}' into element: {}", text, locator);
    }

    /**
     * Waits for an element to be visible, then returns its visible text.
     */
    protected String getText(By locator) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        String text = element.getText();
        logger.debug("Read text '{}' from element: {}", text, locator);
        return text;
    }

    /**
     * Returns true if the element appears within the wait window, false
     * otherwise (instead of throwing) — used for assertions like "is the
     * error message displayed?" where absence is a valid, expected outcome.
     */
    protected boolean isDisplayed(By locator) {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).isDisplayed();
        } catch (Exception e) {
            logger.debug("Element not displayed within wait window: {}", locator);
            return false;
        }
    }

    /**
     * Waits until the page <title> changes to the expected value — useful
     * for verifying navigation completed (e.g. after login redirect).
     */
    protected boolean waitForTitleContains(String partialTitle) {
        return wait.until(ExpectedConditions.titleContains(partialTitle));
    }

    /**
     * Returns the current page title — used by step definitions for assertions.
     */
    public String getPageTitle() {
        return driver.getTitle();
    }

    /**
     * Returns the current page URL — used by step definitions for assertions
     * (e.g. verifying redirect to overview.htm after login).
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
