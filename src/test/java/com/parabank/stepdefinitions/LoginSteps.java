package com.parabank.stepdefinitions;

import com.parabank.drivers.DriverManager;
import com.parabank.pages.LoginPage;
import com.parabank.utilities.ConfigReader;
import com.parabank.utilities.TestDataReader;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

/**
 * LoginSteps
 * --------------------------------------------------------------------------
 * Glue code mapping Gherkin steps from login.feature to LoginPage method
 * calls. Step definitions are intentionally THIN — all Selenium logic lives
 * in LoginPage; this class only orchestrates and asserts.
 *
 * WHY NO @Given("I am logged in") DUPLICATE LOGIC HERE?
 *   TransferFundsSteps needs "logged in" as a precondition too. Rather than
 *   duplicating login logic in two step classes, LoginPage is instantiated
 *   fresh in each step class as needed — cheap to construct (it's a thin
 *   wrapper around the shared WebDriver), so there's no real cost to this.
 * --------------------------------------------------------------------------
 */
public class LoginSteps {

    private LoginPage loginPage;

    @Given("I am on the ParaBank login page")
    public void i_am_on_the_parabank_login_page() {
        loginPage = new LoginPage(DriverManager.getDriver());
        loginPage.navigateToLoginPage(ConfigReader.getBaseUrl());
    }

    @When("I enter a valid username and password")
    public void i_enter_a_valid_username_and_password() {
        loginPage.enterUsername(TestDataReader.get("valid.username"));
        loginPage.enterPassword(TestDataReader.get("valid.password"));
    }

    @When("I enter an invalid username and password")
    public void i_enter_an_invalid_username_and_password() {
        loginPage.enterUsername(TestDataReader.get("invalid.username"));
        loginPage.enterPassword(TestDataReader.get("invalid.password"));
    }

    @And("I click the login button")
    public void i_click_the_login_button() {
        loginPage.clickLogin();
    }

    @Then("I should be redirected to the Accounts Overview page")
    public void i_should_be_redirected_to_the_accounts_overview_page() {
        Assert.assertTrue(loginPage.isAccountsOverviewDisplayed(),
                "Expected 'Accounts Overview' heading to be displayed after successful login, but it was not.");
    }

    @Then("I should see a login error message")
    public void i_should_see_a_login_error_message() {
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "Expected a login error message to be displayed for invalid credentials, but none was found.");
    }
}
