package com.shodrone.customerapp;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppSettings {
    private static final String PROPERTIES_RESOURCE = "application.properties";
    private final Properties properties = new Properties();

    public AppSettings() {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream(PROPERTIES_RESOURCE)) {
            if (stream != null) {
                properties.load(stream);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load application properties from " + PROPERTIES_RESOURCE, e);
        }
    }

    public String serverUrl() {
        return properties.getProperty("server.url", "http://localhost");
    }

    public int serverPort() {
        return properties.getProperty("server.port", "9999")
                .matches("\\d+") ? Integer.parseInt(properties.getProperty("server.port", "9999")) : 9999;
    }

    public boolean isMenuLayoutHorizontal() {
        return "horizontal".equalsIgnoreCase(properties.getProperty("ui.menu.layout", "vertical"));
    }
}