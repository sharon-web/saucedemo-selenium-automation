package com.saucedemo.config;

import java.time.Duration;

/** Run settings, overridable via system properties (e.g. -Dbrowser=firefox -Dheadless=false). */
public final class Config {

    public static final String BASE_URL = System.getProperty("baseUrl", "https://www.saucedemo.com");
    public static final String BROWSER = System.getProperty("browser", "chrome").toLowerCase();
    public static final boolean HEADLESS = Boolean.parseBoolean(System.getProperty("headless", "true"));
    public static final Duration TIMEOUT = Duration.ofSeconds(10);

    private Config() {
    }
}
