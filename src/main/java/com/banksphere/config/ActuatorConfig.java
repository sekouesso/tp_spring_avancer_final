package com.banksphere.config;

import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class ActuatorConfig implements InfoContributor {

    @Override
    public void contribute(Info.Builder builder) {
        Map<String, Object> appInfo = new HashMap<>();
        appInfo.put("name", "BankSphere");
        appInfo.put("version", "1.0");
        appInfo.put("description", "Plateforme bancaire Spring Boot - TP Final");
        appInfo.put("author", "Essolakina");
        appInfo.put("date", "Avril 2026");

        builder.withDetail("application", appInfo);
    }
}