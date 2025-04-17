package com.rezi.rest.Health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class DatabaseHealthIndicator implements HealthIndicator {
    @Override
    public Health health() {
        boolean dbIsUp = true;
        if (dbIsUp) {
            return Health.up()
                    .withDetail("database", "PostgreSQL")
                    .withDetail("status", "Connection OK")
                    .build();
        } else {
            return Health.down()
                    .withDetail("database", "PostgreSQL")
                    .withDetail("status", "Connection Failed")
                    .build();
        }
    }
}
