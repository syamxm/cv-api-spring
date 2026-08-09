package com.syamxm.cvapi.stats;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "umami")
public record UmamiProperties(
        String baseUrl,
        String username,
        String password,
        String websiteId,
        String scriptUrl,
        Duration timeout) {

    public UmamiProperties {
        if (timeout == null) {
            timeout = Duration.ofSeconds(2);
        }
    }

    /** Browser-facing tracker URL; the browser cannot reach the internal {@link #baseUrl}. */
    public boolean isTrackingEnabled() {
        return hasText(scriptUrl) && hasText(websiteId);
    }

    public boolean isConfigured() {
        return hasText(baseUrl) && hasText(username) && hasText(password) && hasText(websiteId);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
