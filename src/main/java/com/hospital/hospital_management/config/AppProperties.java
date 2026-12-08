package com.hospital.hospital_management.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Jwt jwt = new Jwt();
    private String frontendUrl;
    private File file = new File();
    private Admin admin = new Admin();
    private Security security = new Security();

    @Getter
    @Setter
    public static class Jwt {
        private String secret;
        private long accessTokenExpirationMs;
        private long refreshTokenExpirationMs;
    }

    @Getter
    @Setter
    public static class File {
        private String uploadDir;
    }

    @Getter
    @Setter
    public static class Admin {
        private String defaultUsername;
        private String defaultEmail;
        private String defaultPassword;
    }

    @Getter
    @Setter
    public static class Security {
        private int maxLoginAttempts;
        private int lockoutDurationMinutes;
        private int rateLimitRequestsPerMinute;
    }
}