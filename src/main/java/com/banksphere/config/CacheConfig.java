package com.banksphere.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        ConcurrentMapCacheManager cacheManager = new ConcurrentMapCacheManager();

        // Noms des caches utilisés dans ton application
        cacheManager.setCacheNames(java.util.List.of(
                "users",
                "accounts",
                "transactions",
                "dashboard",
                "beneficiaries",
                "documents"
        ));

        System.out.println("✅ CacheManager initialisé avec succès (ConcurrentMap)");
        return cacheManager;
    }
}