package com.credera.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {
    private static final String CONFIG_DIRECTORY = "ConfigFiles/";
    private static final String DEFAULT_CONFIG_FILE = "qa.properties";
    private static final String DEFAULT_BROWSER = "chrome";
    private final Properties properties = new Properties();

    public ConfigReader() {
        loadProperties(resolveConfigFileName());
    }

    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public String getBrowser() {
        return resolveBrowserName();
    }

    private void loadProperties(String fileName) {
        String resourcePath = CONFIG_DIRECTORY + fileName;

        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IllegalArgumentException("Config file not found: " + resourcePath);
            }
            properties.load(inputStream);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load config file: " + resourcePath, e);
        }
    }

    private String resolveConfigFileName() {
        String env = System.getProperty("env");

        if (isBlank(env)) {
            return DEFAULT_CONFIG_FILE;
        }

        switch (env.trim().toLowerCase()) {
            case "qa":
                return "qa.properties";
            case "stg":
                return "stg.properties";
            case "prod":
                return "prod.properties";
            default:
                throw new IllegalArgumentException("Invalid env: " + env + ". Allowed values are qa, stg, prod.");
        }
    }

    private String resolveBrowserName() {
        String browser = System.getProperty("browser");

        if (isBlank(browser)) {
            return DEFAULT_BROWSER;
        }

        switch (browser.trim().toLowerCase()) {
            case "chrome":
            case "firefox":
            case "edge":
                return browser.trim().toLowerCase();
            default:
                throw new IllegalArgumentException("Invalid browser: " + browser
                        + ". Allowed values are chrome, firefox, edge.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
