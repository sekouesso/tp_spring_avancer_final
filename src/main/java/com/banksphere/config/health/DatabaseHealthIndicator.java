package com.banksphere.config.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseHealthIndicator implements HealthIndicator {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseHealthIndicator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Health health() {
        try {
            // Test simple de connexion
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);

            return Health.up()
                    .withDetail("database", "PostgreSQL")
                    .withDetail("status", "CONNECTED")
                    .withDetail("message", "Connexion à la base de données OK")
                    .build();
        } catch (Exception e) {
            return Health.down()
                    .withDetail("database", "PostgreSQL")
                    .withDetail("status", "DISCONNECTED")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}