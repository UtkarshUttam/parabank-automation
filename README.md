# ParaBank Automation Framework

A production-style Selenium + Cucumber BDD + TestNG automation framework targeting
[ParaBank](https://parabank.parasoft.com/parabank/index.htm), Parasoft's public banking demo
application. Built with Page Object Model, centralized configuration, Log4j2 logging, and
ExtentReports for execution reporting.

## Tech Stack

| Layer                  | Technology                          |
|-------------------------|--------------------------------------|
| Language                | Java 17+                            |
| Browser automation      | Selenium WebDriver 4.21              |
| BDD layer               | Cucumber 7.18                       |
| Test runner             | TestNG 7.10                         |
| Build tool              | Maven                               |
| Driver management       | WebDriverManager 5.8                |
| Reporting               | ExtentReports 5.1                   |
| Logging                 | Log4j2 2.23                         |
| Design pattern          | Page Object Model (POM)             |

## Prerequisites

- JDK 17 or higher (`java -version`)
- Maven 3.8+ (`mvn -version`)
- Google Chrome (default browser; Firefox/Edge also supported)
- Git

## Project Structure

```
parabank-automation/
├── src/
│   ├── main/java/com/parabank/
│   │   ├── pages/          → Page Object classes (BasePage, LoginPage, TransferFundsPage)
│   │   ├── utilities/      → ConfigReader, TestDataReader, ScreenshotUtil
│   │   ├── drivers/        → DriverManager (ThreadLocal WebDriver factory)
│   │   ├── constants/      → AppConstants (URLs, timeouts, file paths)
│   │   └── reports/        → ExtentReportManager
│   ├── main/resources/
│   │   └── log4j2.xml      → Logging configuration
│   ├── test/java/com/parabank/
│   │   ├── stepdefinitions/→ Gherkin step glue code
│   │   ├── runners/        → TestRunner (Cucumber-TestNG bridge)
│   │   └── hooks/          → Hooks, ReportHooks (lifecycle management)
│   └── test/resources/
│       ├── features/       → .feature files (Gherkin scenarios)
│       ├── config/         → config.properties (env settings)
│       └── testdata/       → testdata.properties (credentials, amounts)
├── screenshots/             → Failure screenshots (auto-generated)
├── logs/                    → Log4j2 rolling log files (auto-generated)
├── reports/                 → ExtentReports + Cucumber HTML/JSON reports (auto-generated)
├── pom.xml
├── testng.xml
└── README.md
```

## Running the Tests

### Using Maven (command line)

```bash
# Run the full suite (as wired in testng.xml)
mvn clean test

# Override the browser at runtime
mvn clean test -Dbrowser=firefox

# Run headless (e.g. for CI)
mvn clean test -Dbrowser=chrome -Dheadless=true

# Run only a tagged subset
mvn clean test -Dcucumber.filter.tags="@smoke"
```

### From IntelliJ IDEA

1. **File → Open** → select the `parabank-automation` folder → IntelliJ auto-detects the `pom.xml`.
2. Let Maven finish indexing/downloading dependencies (bottom-right progress bar).
3. Install the **Cucumber for Java** and **Gherkin** plugins if prompted (Settings → Plugins).
4. Right-click `testng.xml` → **Run 'testng.xml'**, OR right-click `TestRunner.java` → **Run**.
5. To run a single scenario: open the `.feature` file, click the green ▶ icon next to the scenario.

### From Eclipse

1. **File → Import → Maven → Existing Maven Projects** → select the project root.
2. Install the **Cucumber Eclipse Plugin** from the Eclipse Marketplace.
3. Right-click `testng.xml` → **Run As → TestNG Suite**.
4. Ensure the TestNG plugin (usually bundled with Eclipse) is enabled.

## Viewing Reports

After a run completes:
- **ExtentReports**: open `reports/ParaBank_Automation_Report.html` in any browser.
- **Cucumber native HTML report**: `reports/cucumber-report.html`.
- **Logs**: `logs/automation.log` (rolling, also mirrored to console).
- **Failure screenshots**: `screenshots/` (named `{scenario}_{timestamp}.png`).

## Test Data & Configuration

- `src/test/resources/config/config.properties` — browser, base URL, timeouts, headless toggle.
  Any value can be overridden from the CLI: `-Dbrowser=...`, `-Dheadless=...`.
- `src/test/resources/testdata/testdata.properties` — login credentials and transfer amount.
  **Note**: `valid.username` / `valid.password` must correspond to a user already registered
  on ParaBank's demo site (register once via the site's "Register" page, or point this at any
  existing demo account) — ParaBank resets its database periodically.

## Test Cases

| # | Feature | Scenario | Tags | Description |
|---|---------|----------|------|-------------|
| 1 | Login | Successful login with valid credentials | @smoke, @login | Verifies that a user can successfully log into ParaBank with valid username and password, and is redirected to the Accounts Overview page |
| 2 | Login | Login fails with invalid credentials | @login, @negative | Verifies that the login fails gracefully when invalid credentials are provided, and displays an appropriate error message |
| 3 | Transfer Funds | Transfer funds successfully between own accounts | @smoke, @transfer | Verifies that a logged-in user can successfully transfer funds between their own accounts and receives a confirmation message |

**Note**: Use the `@smoke` tag to run a fast subset of critical scenarios:
```bash
mvn clean test -Dcucumber.filter.tags="@smoke"
```

## Scaling This Framework

This project is deliberately kept small, but every seam needed to grow it is already in place:
- Add a new page → extend `BasePage`, add it under `pages/`.
- Add a new scenario → add a `.feature` file + step definitions; `TestRunner` auto-discovers both.
- Add parallel execution → bump `dataProviderThreadCount` in `testng.xml`; `DriverManager`'s
  `ThreadLocal` design already supports it with zero other code changes.
- Add environments (QA/staging/prod) → introduce `config-qa.properties`, `config-prod.properties`
  and parameterize `ConfigReader`'s file path via a `-Denv=` system property.

## Latest Run Screenshots

Here are screenshots from the most recent test run (stored in the `screenshots/` folder):

| Scenario | Screenshot |
|----------|------------|
| Successful login | ![Successful login](screenshots/Successful_login_with_valid_credentials_20260624_080814.png) |
| Login failed (invalid credentials) | ![Login failed](screenshots/Login_fails_with_invalid_credentials_20260624_080839.png) |
| Transfer funds success | ![Transfer success](screenshots/Transfer_funds_successfully_between_own_accounts_20260624_080905.png) |

Open the `screenshots/` folder to view full-size images.
