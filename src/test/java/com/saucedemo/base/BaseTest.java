package com.saucedemo.base;

import com.codeborne.selenide.logevents.SelenideLogger;
import com.saucedemo.config.SelenideSetup;
import com.saucedemo.extensions.AllureEnvironmentExtension;
import com.saucedemo.extensions.ScreenshotOnFailureExtension;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;

import static com.codeborne.selenide.Selenide.closeWebDriver;

/**
 * Browser lifecycle only. Screenshots and report environment live in their own extensions,
 * so this class has one job.
 *
 * Selenide starts the browser lazily at the first open(...) in each test,
 * and @AfterEach quits it, so every test gets a fresh browser.
 */
@ExtendWith({ScreenshotOnFailureExtension.class, AllureEnvironmentExtension.class})
public abstract class BaseTest {

    private static final String ALLURE_LISTENER = "AllureSelenide";

    @BeforeAll
    static void configureBrowser() {
        SelenideSetup.apply();
        // Turns every Selenide action into a step in the Allure report
        SelenideLogger.addListener(ALLURE_LISTENER, new AllureSelenide()
                .screenshots(false)
                .savePageSource(false));
    }

    @AfterEach
    void closeBrowser() {
        // Quits the whole WebDriver session (like driver.quit()), not just one window
        closeWebDriver();
    }

    @AfterAll
    static void removeReportListener() {
        SelenideLogger.removeListener(ALLURE_LISTENER);
    }
}
