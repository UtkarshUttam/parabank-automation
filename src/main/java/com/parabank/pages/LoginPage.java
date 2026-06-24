package com.parabank.pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * LoginPage
 * --------------------------------------------------------------------------
 * Page Object for ParaBank's "Customer Login" form, which appears on the
 * site's home page (index.htm) sidebar.
 *
 * POM PRINCIPLE APPLIED HERE:
 *   - Locators are private and final — nothing outside this class should
 *     ever know HOW the username field is located. If ParaBank changes the
 *     field's id/name tomorrow, only this file needs an edit.
 *   - Public methods describe BUSINESS ACTIONS ("login", "getErrorMessage"),
 *     not raw Selenium calls. Step definitions call these business methods,
 *     never reach into locators directly.
 * --------------------------------------------------------------------------
 */
public class LoginPage extends BasePage {

    private static final Logger logger = LogManager.getLogger(LoginPage.class);

    // ================== LOCATORS ==================
    // ParaBank's login form uses standard, well-known field names:
    // <input name="username">, <input name="password">, <input value="Log In">
    private final By usernameInput = By.name("username");
    private final By passwordInput = By.name("password");
    private final By loginButton = By.cssSelector("input[value='Log In']");

    // Error banner shown for invalid credentials: <div class="error">...</div>
    private final By errorMessage = By.cssSelector("div.error, span.error");

    // Heading shown on successful login redirect to overview.htm
    private final By accountsOverviewHeading = By.xpath("//h1[contains(text(),'Accounts Overview')]");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Navigates directly to the ParaBank base URL. Kept here (rather than only
     * in Hooks) so any test can explicitly "start fresh" on the login page if needed.
     */
    public LoginPage navigateToLoginPage(String baseUrl) {
        driver.get(baseUrl);
        logger.info("Navigated to ParaBank base URL: {}", baseUrl);
        return this;
    }

    public LoginPage enterUsername(String username) {
        type(usernameInput, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(passwordInput, password);
        return this;
    }

    public void clickLogin() {
        click(loginButton);
        logger.info("Clicked the Log In button.");
    }

    /**
     * Convenience method combining the three discrete actions above into one
     * call — useful for step definitions/hooks that just need "log in" without
     * caring about each micro-step (e.g. the Background step in a feature file).
     */
    public void loginAs(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    /**
     * Returns true if the "Accounts Overview" heading is visible — the
     * definitive signal that login succeeded and the user landed on overview.htm.
     */
    public boolean isAccountsOverviewDisplayed() {
        return isDisplayed(accountsOverviewHeading);
    }

    /**
     * Returns true if ParaBank's inline error banner is visible — signals a
     * failed login attempt (wrong username/password).
     */
    public boolean isErrorMessageDisplayed() {
        return isDisplayed(errorMessage);
    }

    /**
     * Returns the exact error text ParaBank renders, e.g.
     * "The username and password could not be verified."
     */
    public String getErrorMessageText() {
        return getText(errorMessage);
    }
}
