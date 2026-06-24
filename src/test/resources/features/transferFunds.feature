Feature: Funds Transfer
  As a logged-in ParaBank customer
  I want to transfer money between my accounts
  So that I can manage my balances across accounts

  @smoke @transfer
  Scenario: Transfer funds successfully between own accounts
    Given I am logged into ParaBank with valid credentials
    When I navigate to the Transfer Funds page
    And I transfer the test amount between my accounts
    Then I should see a transfer success confirmation
