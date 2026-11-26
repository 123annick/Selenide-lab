package com.saucedemo.config;

/** Thrown when configuration is missing or invalid, so the run stops early with a clear reason. */
public class ConfigurationException extends RuntimeException {

    public ConfigurationException(String message) {
        super(message);
    }

    public ConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}
