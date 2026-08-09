package com.syamxm.cvapi.stats;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.ResourceAccessException;

class LiveStatsServiceTest {

    private static final UmamiProperties CONFIGURED = new UmamiProperties(
            "http://umami.test:3000", "admin", "s3cret", "site-1",
            "https://analytics.test/script.js", Duration.ofSeconds(2));

    private static final UmamiProperties BLANK =
            new UmamiProperties("", "", "", "", "", Duration.ofSeconds(2));

    @Test
    void returnsVisitorCountWhenUmamiResponds() {
        UmamiClient client = mock(UmamiClient.class);
        given(client.fetchActiveVisitors()).willReturn(9);

        LiveStats stats = new LiveStatsService(client, CONFIGURED).getLiveVisitors();

        assertThat(stats.visitors()).isEqualTo(9);
        assertThat(stats.available()).isTrue();
    }

    @Test
    void fallsBackGracefullyWhenUmamiIsDown() {
        UmamiClient client = mock(UmamiClient.class);
        given(client.fetchActiveVisitors())
                .willThrow(new ResourceAccessException("connection timed out"));

        LiveStats stats = new LiveStatsService(client, CONFIGURED).getLiveVisitors();

        assertThat(stats.visitors()).isZero();
        assertThat(stats.available()).isFalse();
    }

    @Test
    void skipsUmamiEntirelyWhenCredentialsAreMissing() {
        UmamiClient client = mock(UmamiClient.class);

        LiveStats stats = new LiveStatsService(client, BLANK).getLiveVisitors();

        assertThat(stats.available()).isFalse();
        org.mockito.Mockito.verifyNoInteractions(client);
    }
}
