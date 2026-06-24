Feature: ParaBank Login
  As a registered ParaBank customer
  I want to log into my online banking account
  So that I can view and manage my accounts

  # ============================================================================
  # @smoke tag lets us run a fast subset of critical scenarios (see testng.xml /
  # CLI: mvn test -Dcucumber.filter.tags="@smoke") without running the full suite.
  # ============================================================================

  @smoke @login
  Scenario: Successful login with valid credentials
    Given I am on the ParaBank login page
    When I enter a valid username and password
    And I click the login button
    Then I should be redirected to the Accounts Overview page

  @login @negative
  Scenario: Login fails with invalid credentials
    Given I am on the ParaBank login page
    When I enter an invalid username and password
    And I click the login button
    Then I should see a login error message
