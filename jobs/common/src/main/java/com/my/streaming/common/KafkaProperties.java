package com.my.streaming.common;

import java.io.InputStream;
import java.util.Properties;

public final class KafkaProperties {
    private static final String RESOURCE_NAME = "kafka.properties";

    private KafkaProperties() {
    }

    public static Properties load() {
        Properties properties = new Properties();
        try (InputStream in = KafkaProperties.class.getClassLoader().getResourceAsStream(RESOURCE_NAME)) {
            if (in == null) {
                throw new IllegalStateException("Missing resource: " + RESOURCE_NAME);
            }
            properties.load(in);
            return properties;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load " + RESOURCE_NAME, e);
        }
    }

    public static String get(Properties properties, String key, String fallback) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim();
    }
}
