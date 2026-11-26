package com.saucedemo.extensions;

import com.saucedemo.config.TestConfig;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Writes environment.properties so the Allure report shows which browser and site were tested. */
public class AllureEnvironmentExtension implements BeforeAllCallback {

    private static final Logger LOG = LoggerFactory.getLogger(AllureEnvironmentExtension.class);

    @Override
    public void beforeAll(ExtensionContext context) {
        // Set by Surefire in pom.xml. When a test is started from the IDE it is absent, and that is fine.
        String resultsDir = System.getProperty("allure.results.directory");
        if (resultsDir == null) {
            LOG.info("allure.results.directory is not set, skipping environment.properties");
            return;
        }
        Properties environment = new Properties();
        environment.setProperty("Base URL", TestConfig.baseUrl());
        environment.setProperty("Browser", TestConfig.browser());
        environment.setProperty("Headless", String.valueOf(TestConfig.headless()));
        environment.setProperty("Remote grid", TestConfig.remoteUrl().orElse("none (local browser)"));
        environment.setProperty("Java", System.getProperty("java.version"));
        environment.setProperty("OS", System.getProperty("os.name"));

        Path file = Path.of(resultsDir, "environment.properties");
        try {
            Files.createDirectories(file.getParent());
            try (OutputStream out = Files.newOutputStream(file)) {
                environment.store(out, "Allure environment");
            }
        } catch (IOException e) {
            // The report is still useful without this widget, so log and carry on
            LOG.warn("Could not write {}", file, e);
        }
    }
}
