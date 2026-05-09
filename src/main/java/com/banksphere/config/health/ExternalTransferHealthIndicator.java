package com.banksphere.config.health;

import com.banksphere.config.AppProperties;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class ExternalTransferHealthIndicator implements HealthIndicator {

    private final AppProperties appProperties;

    public ExternalTransferHealthIndicator(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @Override
    public Health health() {
        boolean enabled = appProperties.getBusiness().isExternalTransferEnabled();

        if (enabled) {
            return Health.up()
                    .withDetail("status", "ENABLED")
                    .withDetail("message", "Virements externes autorisés")
                    .build();
        } else {
            return Health.outOfService()
                    .withDetail("status", "DISABLED")
                    .withDetail("message", "Virements externes désactivés par l'administrateur")
                    .build();
        }
    }
}