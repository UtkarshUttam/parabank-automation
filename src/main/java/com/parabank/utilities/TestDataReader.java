package com.parabank.utilities;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * TestDataReader
 * --------------------------------------------------------------------------
 * Same loading pattern as ConfigReader, but deliberately kept as a SEPARATE
 * class rather than merging the two. Configuration (browser, URLs, timeouts)
 * and test data (credentials, transfer amounts) are different concerns with
 * different owners in a real team — QA leads tune config, test designers own
 * data — so splitting them keeps each file's responsibility unambiguous.
 * --------------------------------------------------------------------------
 */
public final class TestDataReader {

    private static final Logger logger = LogManager.getLogger(TestDataReader.class);
    private static final Properties testData = new Properties();

    static {
        String testDataFilePath = "src/test/resources/testdata/testdata.properties";
        try (FileInputStream fis = new FileInputStream(testDataFilePath)) {
            testData.load(fis);
            logger.info("Loaded test data from {}", testDataFilePath);
        } catch (IOException e) {
            logger.error("Failed to load testdata.properties from {}", testDataFilePath, e);
            throw new RuntimeException("Could not read testdata.properties — aborting test run.", e);
        }
    }

    private TestDataReader() {
    }

    public static String get(String key) {
        String value = testData.getProperty(key);
        if (value == null) {
            logger.warn("Test data key '{}' not found in testdata.properties", key);
        }
        return value;
    }
}
