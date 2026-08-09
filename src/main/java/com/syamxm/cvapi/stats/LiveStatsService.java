package com.syamxm.cvapi.stats;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class LiveStatsService {

    static final String CACHE_NAME = "liveVisitors";

    private static final Logger log = LoggerFactory.getLogger(LiveStatsService.class);

    private final UmamiClient umamiClient;
    private final UmamiProperties properties;

    public LiveStatsService(UmamiClient umamiClient, UmamiProperties properties) {
        this.umamiClient = umamiClient;
        this.properties = properties;
    }

    /**
     * Failures are cached alongside successes: when Umami is unreachable every call would otherwise
     * block for the full timeout, so the CV would slow to a crawl exactly when analytics are down.
     */
    @Cacheable(CACHE_NAME)
    public LiveStats getLiveVisitors() {
        if (!properties.isConfigured()) {
            return LiveStats.unavailable();
        }

        try {
            return new LiveStats(umamiClient.fetchActiveVisitors(), true);
        } catch (Exception ex) {
            log.warn("Umami live visitor lookup failed: {}", ex.getMessage());
            return LiveStats.unavailable();
        }
    }
}
