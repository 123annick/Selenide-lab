package com.saucedemo.extensions;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.WebDriverRunner;
import com.saucedemo.config.TestConfig;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.openqa.selenium.OutputType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Takes the screenshot when a test fails.
 *
 * JUnit calls handleTestExecutionException as soon as the test method throws, which is
 * BEFORE @AfterEach closes the browser. A TestWatcher or AfterEachCallback would run after
 * @AfterEach, when there is no browser left to photograph.
 */
public class ScreenshotOnFailureExtension implements TestExecutionExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ScreenshotOnFailureExtension.class);

    @Override
    public void handleTestExecutionException(ExtensionContext context, Throwable failure) throws Throwable {
        captureScreenshot(context);
        throw failure; // keep the original failure as the test result
    }

    private void captureScreenshot(ExtensionContext context) {
        if (!WebDriverRunner.hasWebDriverStarted()) {
            LOG.warn("No browser was open for '{}', so no screenshot was taken", context.getDisplayName());
            return;
        }
        try {
            byte[] png = Selenide.screenshot(OutputType.BYTES);
            Path file = saveToDisk(context, png);
            Allure.addAttachment("Screenshot on failure", "image/png", new ByteArrayInputStream(png), "png");
            LOG.info("Screenshot saved to {}", file.toAbsolutePath());
        } catch (IOException | RuntimeException e) {
            // A screenshot problem must never replace the real reason the test failed
            LOG.warn("Could not take screenshot for '{}'", context.getDisplayName(), e);
        }
    }

    private Path saveToDisk(ExtensionContext context, byte[] png) throws IOException {
        Path folder = Path.of(TestConfig.screenshotsDir());
        Files.createDirectories(folder);
        String name = context.getRequiredTestClass().getSimpleName() + "_"
                + context.getRequiredTestMethod().getName() + "_" + System.currentTimeMillis() + ".png";
        return Files.write(folder.resolve(name), png);
    }
}
