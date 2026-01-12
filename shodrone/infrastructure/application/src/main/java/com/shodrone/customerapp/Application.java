package com.shodrone.customerapp;

import eapli.framework.util.Utility;

@Utility
public class Application {

    public static final String VERSION = "v1";
    public static final String COPYRIGHT = "(C) Intercontinental";

    private static final AppSettings SETTINGS = new AppSettings();

    public static AppSettings settings() {
        return SETTINGS;
    }

    private Application() {
        // private visibility to ensure singleton & utility
    }
}
