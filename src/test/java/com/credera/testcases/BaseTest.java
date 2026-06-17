package com.credera.testcases;

import com.credera.listeners.CustomTestListener;
import com.credera.utils.ConfigReader;
import com.credera.utils.DriverFactory;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Listeners(CustomTestListener.class)
public class BaseTest {
    private static final ThreadLocal<ConfigReader> CONFIG_READER = new ThreadLocal<>();

    @BeforeMethod(alwaysRun = true)
    public void setup() {
        ConfigReader configReader = new ConfigReader();
        CONFIG_READER.set(configReader);

        WebDriver driver = DriverFactory.initDriver(configReader.getBrowser());
        driver.manage().window().maximize();

        String url = configReader.getProperty("url");
        if (url != null && !url.trim().isEmpty()) {
            driver.get(url);
        }
    }

    @AfterMethod(alwaysRun = true)
    public void teardown() {
        DriverFactory.quitDriver();
        CONFIG_READER.remove();
    }

    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }

    protected ConfigReader getConfigReader() {
        ConfigReader configReader = CONFIG_READER.get();

        if (configReader == null) {
            throw new IllegalStateException("ConfigReader is not initialized for the current thread.");
        }

        return configReader;
    }

    public String takeScreenshot(String testName) {
        try {
            Path screenshotDirectory = Path.of("target", "extent-reports", "screenshots");
            Files.createDirectories(screenshotDirectory);

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
            String screenshotName = sanitizeFileName(testName) + "_" + timestamp + ".png";
            Path screenshotPath = screenshotDirectory.resolve(screenshotName);

            File source = ((TakesScreenshot) getDriver()).getScreenshotAs(OutputType.FILE);
            Files.copy(source.toPath(), screenshotPath);

            return "screenshots/" + screenshotName;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to save screenshot for test: " + testName, e);
        }
    }

    private String sanitizeFileName(String fileName) {
        return fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
