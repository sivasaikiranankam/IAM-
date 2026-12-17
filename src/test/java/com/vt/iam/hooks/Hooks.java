package com.vt.iam.hooks;

import com.vt.iam.app.DemoIamServer;
import com.vt.iam.utils.DriverFactory;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.nio.file.Files;
import java.nio.file.Path;

public class Hooks {
    public static WebDriver driver;

    @BeforeAll
    public static void startDemoApplication() {
        DemoIamServer.start();
    }

    @AfterAll
    public static void stopDemoApplication() {
        DemoIamServer.stop();
    }

    @Before
    public void startBrowserForUiScenarios(Scenario scenario) {
        if (scenario.getSourceTagNames().contains("@ui")) {
            driver = DriverFactory.createDriver();
        }
    }

    @After
    public void closeBrowserAndCaptureEvidence(Scenario scenario) {
        if (driver == null) return;

        try {
            if (scenario.isFailed()) {
                byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                scenario.attach(screenshot, "image/png", "Failure Screenshot");

                Path folder = Path.of("target", "screenshots");
                Files.createDirectories(folder);
                String safeName = scenario.getName().replaceAll("[^a-zA-Z0-9-_]", "_");
                Files.write(folder.resolve(safeName + ".png"), screenshot);
            }
        } catch (Exception e) {
            System.out.println("Could not capture screenshot: " + e.getMessage());
        } finally {
            driver.quit();
            driver = null;
            System.out.println("Chrome browser closed after scenario.");
        }
    }
}
