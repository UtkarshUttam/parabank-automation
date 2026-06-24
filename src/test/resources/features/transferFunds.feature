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

  @transfer
  Scenario: Transfer a small amount successfully
    Given I am logged into ParaBank with valid credentials
    When I navigate to the Transfer Funds page
    And I transfer "25.00" between my accounts
    Then I should see a transfer success confirmation

  @transfer
  Scenario: Transfer a larger amount successfully
    Given I am logged into ParaBank with valid credentials
    When I navigate to the Transfer Funds page
    And I transfer "250.00" between my accounts
    Then I should see a transfer success confirmation

  @transfer @edge
  Scenario: Transfer zero amount (edge case)
    Given I am logged into ParaBank with valid credentials
    When I navigate to the Transfer Funds page
    And I transfer "0.00" between my accounts
    Then I should see a transfer success confirmation

  @negative
  Scenario: Transfer amount greater than balance (insufficient funds)
    Given I am logged into ParaBank with valid credentials
    When I navigate to the Transfer Funds page
    And I transfer "9999999.00" between my accounts
    Then I should see a transfer failure message

  @negative
  Scenario: Transfer negative amount (invalid input)
    Given I am logged into ParaBank with valid credentials
    When I navigate to the Transfer Funds page
    And I transfer "-50.00" between my accounts
    Then I should see a transfer failure message
