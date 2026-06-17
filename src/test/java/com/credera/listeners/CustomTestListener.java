package com.credera.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.credera.testcases.BaseTest;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.nio.file.Files;
import java.nio.file.Path;

public class CustomTestListener implements ITestListener {
    private static final ExtentReports EXTENT_REPORTS = createExtentReports();
    private static final ThreadLocal<ExtentTest> EXTENT_TEST = new ThreadLocal<>();

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTest test = EXTENT_REPORTS.createTest(result.getMethod().getMethodName());
        EXTENT_TEST.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        EXTENT_TEST.get().log(Status.PASS, "Test passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = EXTENT_TEST.get();
        test.log(Status.FAIL, result.getThrowable());

        Object testInstance = result.getInstance();
        if (testInstance instanceof BaseTest) {
            BaseTest baseTest = (BaseTest) testInstance;
            String screenshotPath = baseTest.takeScreenshot(result.getMethod().getMethodName());

            test.info("Screenshot saved at: " + screenshotPath);
            test.addScreenCaptureFromPath(screenshotPath, "Failure Screenshot");
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        EXTENT_TEST.get().log(Status.SKIP, result.getThrowable());
    }

    @Override
    public void onFinish(ITestContext context) {
        EXTENT_REPORTS.flush();
        EXTENT_TEST.remove();
    }

    private static ExtentReports createExtentReports() {
        Path reportDirectory = Path.of("target", "extent-reports");
        try {
            Files.createDirectories(reportDirectory);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to create extent report directory.", e);
        }

        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(
                reportDirectory.resolve("ExtentReport.html").toString()
        );
        sparkReporter.config().setDocumentTitle("CICD Automation Report");
        sparkReporter.config().setReportName("Test Execution Report");

        ExtentReports extentReports = new ExtentReports();
        extentReports.attachReporter(sparkReporter);
        extentReports.setSystemInfo("Environment", System.getProperty("env", "qa"));
        extentReports.setSystemInfo("Browser", System.getProperty("browser", "chrome"));
        return extentReports;
    }
}
