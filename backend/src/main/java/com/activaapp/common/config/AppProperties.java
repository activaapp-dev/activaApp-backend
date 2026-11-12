package com.activaapp.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Jwt jwt = new Jwt();
    private final Cors cors = new Cors();
    private final Reset reset = new Reset();
    private final Seed seed = new Seed();
    private final Mongo mongo = new Mongo();

    public Jwt getJwt() {
        return jwt;
    }

    public Cors getCors() {
        return cors;
    }

    public Reset getReset() {
        return reset;
    }

    public Seed getSeed() {
        return seed;
    }

    public Mongo getMongo() {
        return mongo;
    }

    public static class Jwt {

        private String secret;
        private int expiresMin = 30;
        private int refreshDays = 7;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public int getExpiresMin() {
            return expiresMin;
        }

        public void setExpiresMin(int expiresMin) {
            this.expiresMin = expiresMin;
        }

        public int getRefreshDays() {
            return refreshDays;
        }

        public void setRefreshDays(int refreshDays) {
            this.refreshDays = refreshDays;
        }
    }

    public static class Cors {

        private List<String> allowedOrigins = List.of("http://localhost:5173");

        public List<String> getAllowedOrigins() {
            return allowedOrigins;
        }

        public void setAllowedOrigins(List<String> allowedOrigins) {
            this.allowedOrigins = allowedOrigins;
        }
    }

    public static class Reset {

        private boolean exposeToken = true;
        private int ttlMin = 30;

        public boolean isExposeToken() {
            return exposeToken;
        }

        public void setExposeToken(boolean exposeToken) {
            this.exposeToken = exposeToken;
        }

        public int getTtlMin() {
            return ttlMin;
        }

        public void setTtlMin(int ttlMin) {
            this.ttlMin = ttlMin;
        }
    }

    public static class Seed {

        private boolean admin = true;
        private String adminEmail = "admin@activaapp.local";
        private String adminPassword = "Admin1234";

        public boolean isAdmin() {
            return admin;
        }

        public void setAdmin(boolean admin) {
            this.admin = admin;
        }

        public String getAdminEmail() {
            return adminEmail;
        }

        public void setAdminEmail(String adminEmail) {
            this.adminEmail = adminEmail;
        }

        public String getAdminPassword() {
            return adminPassword;
        }

        public void setAdminPassword(String adminPassword) {
            this.adminPassword = adminPassword;
        }
    }

    public static class Mongo {

        private boolean indexesEnabled = true;

        public boolean isIndexesEnabled() {
            return indexesEnabled;
        }

        public void setIndexesEnabled(boolean indexesEnabled) {
            this.indexesEnabled = indexesEnabled;
        }
    }
}
