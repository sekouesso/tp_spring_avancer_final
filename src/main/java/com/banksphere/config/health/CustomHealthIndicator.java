package com.banksphere.config.health;

import com.banksphere.config.AppProperties;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class CustomHealthIndicator implements HealthIndicator {

    private final AppProperties appProperties;

    public CustomHealthIndicator(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @Override
    public Health health() {
        Health.Builder builder = Health.up();

        // Vérification feature flags métier
        builder.withDetail("externalTransferEnabled",
                appProperties.getBusiness().isExternalTransferEnabled());

        builder.withDetail("otpEnabled",
                appProperties.getSecurity().isOtpEnabled());

        builder.withDetail("dailyTransferLimit",
                appProperties.getBusiness().getDailyTransferLimit());

        // Statut global
        builder.withDetail("application", "BankSphere")
                .withDetail("version", "1.0")
                .withDetail("environment", "dev");

        return builder.build();
    }
}
