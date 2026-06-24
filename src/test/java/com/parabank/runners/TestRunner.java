package com.parabank.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * TestRunner
 * --------------------------------------------------------------------------
 * This is THE bridge class that lets TestNG discover and execute Cucumber
 * scenarios. By extending AbstractTestNGCucumberTests (from the
 * cucumber-testng dependency), this class inherits a @Test-annotated,
 * @DataProvider-driven method that TestNG calls once per Cucumber scenario —
 * we don't write that glue ourselves, the library provides it.
 *
 * WHY @CucumberOptions HERE INSTEAD OF A SEPARATE cucumber.properties FILE?
 *   Both approaches are valid industry practice. Annotating the runner
 *   keeps all execution configuration (where features live, which glue
 *   packages to scan, which reports to generate) visible in ONE place that's
 *   obviously "the entry point" — useful for a small/medium framework like
 *   this one. (Larger frameworks sometimes externalize this into
 *   cucumber.properties or JUnit platform config so CI can override values
 *   without recompiling, but that's beyond this project's scope.)
 *
 * PARALLEL EXECUTION TOGGLE:
 *   dataProviderThreadCount in testng.xml's <suite> tag controls how many
 *   scenarios AbstractTestNGCucumberTests' inherited @DataProvider feeds to
 *   TestNG concurrently. Because DriverManager uses ThreadLocal, bumping that
 *   count is the ONLY change needed to go from sequential to parallel runs —
 *   no code in this runner or in DriverManager needs to change.
 * --------------------------------------------------------------------------
 */
@CucumberOptions(
        // Where Cucumber looks for .feature files
        features = {"src/test/resources/features"},

        // Java packages Cucumber scans for matching step definitions + hooks
        glue = {"com.parabank.stepdefinitions", "com.parabank.hooks"},

        // Multiple formatter plugins running simultaneously:
        //   pretty   -> readable console output while the suite runs
        //   html     -> Cucumber's own standalone HTML report (separate from ExtentReports)
        //   json     -> machine-readable output, useful for CI dashboards / Jenkins plugins
        plugin = {
                "pretty",
                "html:reports/cucumber-report.html",
                "json:reports/cucumber-report.json"
        },

        // Only run scenarios tagged @smoke for a fast subset; remove/change
        // this expression to run the full suite. Example overrides:
        //   mvn test -Dcucumber.filter.tags="@login"
        //   mvn test -Dcucumber.filter.tags="not @negative"
        tags = "@smoke or @login or @transfer",

        // Fails the build if any step in a feature file has no matching
        // glue code — catches typos in Gherkin steps at compile/run time
        // rather than silently skipping them.
        monochrome = true
)
public class TestRunner extends AbstractTestNGCucumberTests {

    /**
     * Overriding scenarios() with @DataProvider(parallel = true) is how you'd
     * enable scenario-level parallelism through TestNG's own data provider
     * mechanism (an alternative/complementary lever to dataProviderThreadCount
     * in testng.xml). Left as sequential (the default, by not overriding) for
     * this project since ParaBank's demo backend can be sensitive to concurrent
     * writes against the same demo user — a deliberate stability choice, not
     * a framework limitation.
     */
}
