package com.syamxm.cvapi.stats;

import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/**
 * Talks to Umami 3.x. Auth is a bearer token from {@code POST /api/auth/login}; the token is held
 * until the server rejects it, at which point a single re-login is attempted.
 */
@Component
public class UmamiClient {

    private final RestClient restClient;
    private final UmamiProperties properties;
    private final AtomicReference<String> cachedToken = new AtomicReference<>();

    public UmamiClient(RestClient umamiRestClient, UmamiProperties properties) {
        this.restClient = umamiRestClient;
        this.properties = properties;
    }

    public int fetchActiveVisitors() {
        try {
            return requestActiveVisitors(token());
        } catch (HttpClientErrorException.Unauthorized ex) {
            cachedToken.set(null);
            return requestActiveVisitors(token());
        }
    }

    private int requestActiveVisitors(String token) {
        ActiveVisitors response = restClient.get()
                .uri("/api/websites/{websiteId}/active", properties.websiteId())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .body(ActiveVisitors.class);

        return response == null ? 0 : response.visitors();
    }

    private String token() {
        String existing = cachedToken.get();
        if (existing != null) {
            return existing;
        }

        LoginResponse login = restClient.post()
                .uri("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "username", properties.username(),
                        "password", properties.password()))
                .retrieve()
                .body(LoginResponse.class);

        if (login == null || login.token() == null) {
            throw new IllegalStateException("Umami login returned no token");
        }

        cachedToken.set(login.token());
        return login.token();
    }

    record LoginResponse(String token) {
    }

    record ActiveVisitors(int visitors) {
    }
}
