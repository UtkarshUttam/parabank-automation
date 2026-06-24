package com.parabank.pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/**
 * TransferFundsPage
 * --------------------------------------------------------------------------
 * Page Object for ParaBank's "Transfer Funds" page (transfer.htm), reached
 * via the left-nav link after logging in.
 *
 * ParaBank's transfer form has three parts:
 *   1. Amount input field
 *   2. "From Account" dropdown (<select id="fromAccountId">)
 *   3. "To Account" dropdown   (<select id="toAccountId">)
 *   then a submit button, after which a confirmation panel renders showing
 *   "Transfer Complete!" and the from/to account numbers + amount.
 * --------------------------------------------------------------------------
 */
public class TransferFundsPage extends BasePage {

    private static final Logger logger = LogManager.getLogger(TransferFundsPage.class);

    // ================== LOCATORS ==================
    private final By transferFundsNavLink = By.linkText("Transfer Funds");
    private final By amountInput = By.id("amount");
    private final By fromAccountDropdown = By.id("fromAccountId");
    private final By toAccountDropdown = By.id("toAccountId");
    private final By transferButton = By.cssSelector("input[value='Transfer']");

    // Confirmation panel shown after a successful transfer
    private final By transferCompleteHeading = By.xpath("//h1[contains(text(),'Transfer Complete')]");
    private final By confirmationAmount = By.id("amountResult");
    private final By confirmationFromAccount = By.id("fromAccountIdResult");
    private final By confirmationToAccount = By.id("toAccountIdResult");

    public TransferFundsPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Clicks the "Transfer Funds" left-nav link from any logged-in page.
     * Returns 'this' (fluent style) so step definitions can chain calls,
     * e.g. transferFundsPage.navigateToTransferFunds().enterAmount("100").
     */
    public TransferFundsPage navigateToTransferFunds() {
        click(transferFundsNavLink);
        logger.info("Navigated to Transfer Funds page.");
        return this;
    }

    public TransferFundsPage enterAmount(String amount) {
        type(amountInput, amount);
        return this;
    }

    /**
     * Selects the "From" account by its visible list position (0 = first
     * account in the dropdown). ParaBank seeds each demo user with at least
     * one checking account, so index 0 reliably exists for any logged-in user
     * — this avoids hardcoding a specific account NUMBER that differs per user.
     */
    public TransferFundsPage selectFromAccountByIndex(int index) {
        Select dropdown = new Select(driver.findElement(fromAccountDropdown));
        dropdown.selectByIndex(index);
        logger.info("Selected 'From Account' at index {}", index);
        return this;
    }

    /**
     * Selects the "To" account. If the user has 2+ accounts, index 1 picks a
     * DIFFERENT account than index 0 — avoiding a same-account transfer,
     * which ParaBank technically allows but doesn't represent a realistic
     * "transfer between accounts" scenario.
     */
    public TransferFundsPage selectToAccountByIndex(int index) {
        Select dropdown = new Select(driver.findElement(toAccountDropdown));
        dropdown.selectByIndex(index);
        logger.info("Selected 'To Account' at index {}", index);
        return this;
    }

    /**
     * Returns how many accounts are available in the "From" dropdown — useful
     * for step definitions to decide whether a second account exists before
     * attempting selectToAccountByIndex(1).
     */
    public int getAvailableAccountCount() {
        Select dropdown = new Select(driver.findElement(fromAccountDropdown));
        List<String> options = dropdown.getOptions().stream().map(o -> o.getText()).toList();
        return options.size();
    }

    public void clickTransfer() {
        click(transferButton);
        logger.info("Clicked the Transfer button.");
    }

    /**
     * Returns true once the "Transfer Complete!" confirmation heading renders.
     */
    public boolean isTransferSuccessful() {
        return isDisplayed(transferCompleteHeading);
    }

    public String getConfirmedAmount() {
        return getText(confirmationAmount);
    }

    public String getConfirmedFromAccount() {
        return getText(confirmationFromAccount);
    }

    public String getConfirmedToAccount() {
        return getText(confirmationToAccount);
    }
}
