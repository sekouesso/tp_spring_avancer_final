package com.banksphere.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration structurée (non persistée en base)
 * Correspond à la partie "configuration structurée" de la section 4.6
 */
@Data
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Security security = new Security();
    private Business business = new Business();
    private Document document = new Document();
    private JwtToken jwtToken = new JwtToken();

    @Data
    public static class Security {
        private boolean otpEnabled = true;
        private int otpExpirationMinutes = 5;
        private int maxOtpAttempts = 3;
    }

    @Data
    public static class JwtToken {
        private String secret="WF/29nD4mEuoAPoNXJpRfB8hfw8+x8fAMjyR1r+WS6Rvzka/otg2InAhxa4zyuJ5nEiqtsTcVgLqC5d6/pqumA==";
        private long accessTokenExpirationMs=86400000;
        private long refreshTokenExpirationMs=604800000;
        private long cookieMaxAge=86400;
        private String accessCookieName="jwt-token";
        private String refreshCookieName="refresh-token";
        private boolean cookieSecure=false;
        private String cookieSameSite="Lax";
    }

    @Data
    public static class Business {
        private long transferOtpThreshold = 500000;
        private boolean externalTransferEnabled = true;
        private boolean beneficiaryCreationEnabled = true;   // ← Nouveau flag
        private String defaultCurrency = "XOF";
        private long dailyTransferLimit = 5000000;
    }

    @Data
    public static class Document {
        private String uploadDir = "./uploads/documents";
        private String baseUrl = "/documents";
        private boolean documentGenerationEnabled = true;
    }
}