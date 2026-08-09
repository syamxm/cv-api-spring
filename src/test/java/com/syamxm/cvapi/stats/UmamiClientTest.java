package com.syamxm.cvapi.stats;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withUnauthorizedRequest;

import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class UmamiClientTest {

    private static final String BASE_URL = "http://umami.test:3000";
    private static final String LOGIN_URL = BASE_URL + "/api/auth/login";
    private static final String ACTIVE_URL =
            BASE_URL + "/api/websites/2c3f1b90-0000-4000-8000-000000000001/active";

    private static final UmamiProperties PROPERTIES = new UmamiProperties(
            BASE_URL, "admin", "s3cret",
            "2c3f1b90-0000-4000-8000-000000000001",
            "https://analytics.test/script.js", Duration.ofSeconds(2));

    private MockRestServiceServer server;
    private UmamiClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        server = MockRestServiceServer.bindTo(builder).build();
        client = new UmamiClient(builder.build(), PROPERTIES);
    }

    @Test
    void logsInThenReadsActiveVisitors() {
        server.expect(requestTo(LOGIN_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.password").value("s3cret"))
                .andRespond(withSuccess(
                        "{\"token\":\"tok-123\",\"user\":{\"id\":\"u1\",\"isAdmin\":true}}",
                        MediaType.APPLICATION_JSON));

        server.expect(requestTo(ACTIVE_URL))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer tok-123"))
                .andRespond(withSuccess("{\"visitors\":7}", MediaType.APPLICATION_JSON));

        assertThat(client.fetchActiveVisitors()).isEqualTo(7);
        server.verify();
    }

    @Test
    void reusesTokenAcrossCalls() {
        server.expect(ExpectedCount.once(), requestTo(LOGIN_URL))
                .andRespond(withSuccess("{\"token\":\"tok-123\"}", MediaType.APPLICATION_JSON));
        server.expect(ExpectedCount.twice(), requestTo(ACTIVE_URL))
                .andExpect(header("Authorization", "Bearer tok-123"))
                .andRespond(withSuccess("{\"visitors\":3}", MediaType.APPLICATION_JSON));

        assertThat(client.fetchActiveVisitors()).isEqualTo(3);
        assertThat(client.fetchActiveVisitors()).isEqualTo(3);
        server.verify();
    }

    @Test
    void reAuthenticatesOnceWhenTokenIsRejected() {
        server.expect(requestTo(LOGIN_URL))
                .andRespond(withSuccess("{\"token\":\"stale\"}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(ACTIVE_URL))
                .andExpect(header("Authorization", "Bearer stale"))
                .andRespond(withUnauthorizedRequest());
        server.expect(requestTo(LOGIN_URL))
                .andRespond(withSuccess("{\"token\":\"fresh\"}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(ACTIVE_URL))
                .andExpect(header("Authorization", "Bearer fresh"))
                .andRespond(withSuccess("{\"visitors\":12}", MediaType.APPLICATION_JSON));

        assertThat(client.fetchActiveVisitors()).isEqualTo(12);
        server.verify();
    }

    @Test
    void propagatesServerFailure() {
        server.expect(requestTo(LOGIN_URL))
                .andRespond(withSuccess("{\"token\":\"tok\"}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(ACTIVE_URL)).andRespond(withServerError());

        assertThatThrownBy(() -> client.fetchActiveVisitors()).isInstanceOf(Exception.class);
    }
}
