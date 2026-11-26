package com.saucedemo.config;

import com.codeborne.selenide.Configuration;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.chrome.ChromeOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/** Copies TestConfig values into Selenide's Configuration. Selenide then creates the driver itself. */
public final class SelenideSetup {

    private static final Logger LOG = LoggerFactory.getLogger(SelenideSetup.class);

    private SelenideSetup() {
    }

    public static void apply() {
        Configuration.baseUrl = TestConfig.baseUrl();
        Configuration.browser = TestConfig.browser();
        Configuration.headless = TestConfig.headless();
        Configuration.timeout = TestConfig.timeoutMillis();
        Configuration.pageLoadTimeout = TestConfig.pageLoadTimeoutMillis();
        Configuration.browserSize = TestConfig.browserSize();
        Configuration.remote = TestConfig.remoteUrl().orElse(null);
        Configuration.browserCapabilities = capabilitiesFor(Configuration.browser);

        // Screenshots are taken in one place only: ScreenshotOnFailureExtension
        Configuration.screenshots = false;
        Configuration.savePageSource = false;

        LOG.info("Browser={} headless={} remote={} baseUrl={}", Configuration.browser,
                Configuration.headless, Configuration.remote == null ? "local" : Configuration.remote,
                Configuration.baseUrl);
    }

    private static MutableCapabilities capabilitiesFor(String browser) {
        if (!"chrome".equals(browser)) {
            return new MutableCapabilities();
        }
        ChromeOptions options = new ChromeOptions();
        // Swag Labs' demo password is on public breach lists, so Chrome shows a
        // "change your password" dialog that blocks clicks in headed runs.
        options.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        return options;
    }
}
