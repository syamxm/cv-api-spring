package com.syamxm.cvapi.stats;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "umami")
public record UmamiProperties(
        String baseUrl,
        String username,
        String password,
        String websiteId,
        Duration timeout) {

    public UmamiProperties {
        if (timeout == null) {
            timeout = Duration.ofSeconds(2);
        }
    }

    public boolean isConfigured() {
        return hasText(baseUrl) && hasText(username) && hasText(password) && hasText(websiteId);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
