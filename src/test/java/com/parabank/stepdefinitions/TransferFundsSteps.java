package com.parabank.stepdefinitions;

import com.parabank.drivers.DriverManager;
import com.parabank.pages.LoginPage;
import com.parabank.pages.TransferFundsPage;
import com.parabank.utilities.ConfigReader;
import com.parabank.utilities.TestDataReader;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

/**
 * TransferFundsSteps
 * --------------------------------------------------------------------------
 * Glue code for transferFunds.feature. Notice the Given step here performs
 * its OWN login flow (rather than depending on LoginSteps' field) — Cucumber
 * instantiates a fresh object per step-definition CLASS per scenario, but
 * different step classes don't share instance state automatically unless
 * wired through a dependency-injection module (PicoContainer/Spring). For a
 * framework this size, keeping each step class self-sufficient is simpler
 * and avoids needing a DI container — a deliberate scope decision.
 * --------------------------------------------------------------------------
 */
public class TransferFundsSteps {

    private TransferFundsPage transferFundsPage;

    @Given("I am logged into ParaBank with valid credentials")
    public void i_am_logged_into_parabank_with_valid_credentials() {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        loginPage.navigateToLoginPage(ConfigReader.getBaseUrl());
        loginPage.loginAs(TestDataReader.get("valid.username"), TestDataReader.get("valid.password"));

        Assert.assertTrue(loginPage.isAccountsOverviewDisplayed(),
                "Precondition failed: could not log in with valid credentials before testing fund transfer.");
    }

    @When("I navigate to the Transfer Funds page")
    public void i_navigate_to_the_transfer_funds_page() {
        transferFundsPage = new TransferFundsPage(DriverManager.getDriver());
        transferFundsPage.navigateToTransferFunds();
    }

    @And("I transfer the test amount between my accounts")
    public void i_transfer_the_test_amount_between_my_accounts() {
        String amount = TestDataReader.get("transfer.amount");
        transferFundsPage.enterAmount(amount);
        transferFundsPage.selectFromAccountByIndex(0);

        // Only pick a distinct "To" account if the demo user actually has 2+
        // accounts; otherwise fall back to the same single account ParaBank provides.
        int accountCount = transferFundsPage.getAvailableAccountCount();
        int toIndex = accountCount > 1 ? 1 : 0;
        transferFundsPage.selectToAccountByIndex(toIndex);

        transferFundsPage.clickTransfer();
    }

    @And("I transfer {string} between my accounts")
    public void i_transfer_between_my_accounts(String amount) {
        // Reuse the same transfer flow but with an explicit amount passed from the feature
        if (transferFundsPage == null) {
            transferFundsPage = new TransferFundsPage(DriverManager.getDriver());
        }

        transferFundsPage.enterAmount(amount);
        transferFundsPage.selectFromAccountByIndex(0);

        int accountCount = transferFundsPage.getAvailableAccountCount();
        int toIndex = accountCount > 1 ? 1 : 0;
        transferFundsPage.selectToAccountByIndex(toIndex);

        transferFundsPage.clickTransfer();
    }

    @Then("I should see a transfer success confirmation")
    public void i_should_see_a_transfer_success_confirmation() {
        Assert.assertTrue(transferFundsPage.isTransferSuccessful(),
                "Expected 'Transfer Complete!' confirmation to be displayed, but it was not.");
    }

    @Then("I should see a transfer failure message")
    public void i_should_see_a_transfer_failure_message() {
        // For negative tests, ensure the success confirmation is NOT shown.
        // A more specific error check can be added if the app displays a distinct error element.
        Assert.assertFalse(transferFundsPage.isTransferSuccessful(),
                "Expected transfer to fail, but a success confirmation was displayed.");
    }
}
