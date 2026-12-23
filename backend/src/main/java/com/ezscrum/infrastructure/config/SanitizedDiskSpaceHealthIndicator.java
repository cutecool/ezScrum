package com.ezscrum.infrastructure.config;

import java.io.File;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Custom diskSpace {@link HealthIndicator} that reports the relative logical root {@code ezscrum_home}
 * instead of leaking the absolute OS filesystem path in {@code /actuator/health}.
 */
@Component("diskSpace")
public class SanitizedDiskSpaceHealthIndicator implements HealthIndicator {

    private static final long DEFAULT_THRESHOLD_BYTES = 10L * 1024L * 1024L;
    private static final String LOGICAL_ROOT_PATH = "ezscrum_home";

    @Override
    public Health health() {
        File root = new File(".");
        long freeBytes = root.getUsableSpace();
        long totalBytes = root.getTotalSpace();
        boolean exists = root.exists();
        Health.Builder builder = (exists && freeBytes >= DEFAULT_THRESHOLD_BYTES)
                ? Health.up()
                : Health.down();
        return builder
                .withDetail("total", totalBytes)
                .withDetail("free", freeBytes)
                .withDetail("threshold", DEFAULT_THRESHOLD_BYTES)
                .withDetail("path", LOGICAL_ROOT_PATH)
                .withDetail("exists", exists)
                .build();
    }
}
