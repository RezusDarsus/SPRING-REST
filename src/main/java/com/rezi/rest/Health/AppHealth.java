package com.rezi.rest.Health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;

public class AppHealth implements HealthIndicator {
    @Override
    public Health health() {
        boolean appRunning = true;
        if (appRunning) {
            return Health.up().withDetail("app", "Running").build();
        } else {
            return Health.down().withDetail("app", "Not Running").build();
        }
    }

}
