package com.syamxm.cvapi.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.syamxm.cvapi.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalManagementPort;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "management.server.port=0")
@Import(TestcontainersConfiguration.class)
class SecurityConfigTest {

    @LocalServerPort
    private int serverPort;

    @LocalManagementPort
    private int managementPort;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void managementRunsOnASeparatePort() {
        assertThat(managementPort).isNotEqualTo(serverPort);
    }

    @Test
    void actuatorIsNotReachableOnThePublicPort() {
        ResponseEntity<String> response =
                restTemplate.getForEntity(url(serverPort, "/actuator/health"), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void healthIsReachableOnTheManagementPort() {
        ResponseEntity<String> response =
                restTemplate.getForEntity(url(managementPort, "/actuator/health"), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("\"status\":\"UP\"");
    }

    @Test
    void unexposedActuatorEndpointsStayHiddenOnTheManagementPort() {
        ResponseEntity<String> response =
                restTemplate.getForEntity(url(managementPort, "/actuator/env"), String.class);

        assertThat(response.getStatusCode())
                .isIn(HttpStatus.NOT_FOUND, HttpStatus.FORBIDDEN, HttpStatus.UNAUTHORIZED);
    }

    @Test
    void publicReadsRequireNoAuthentication() {
        assertThat(restTemplate.getForEntity(url(serverPort, "/api/cv"), String.class)
                .getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(restTemplate.getForEntity(url(serverPort, "/api/cv/resume"), String.class)
                .getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(restTemplate.getForEntity(url(serverPort, "/api/v1/stats/live"), String.class)
                .getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void securityHeadersArePresentOnPublicResponses() {
        ResponseEntity<String> response =
                restTemplate.getForEntity(url(serverPort, "/api/cv"), String.class);

        assertThat(response.getHeaders().getFirst("X-Content-Type-Options")).isEqualTo("nosniff");
        assertThat(response.getHeaders().getFirst("X-Frame-Options")).isEqualTo("DENY");
    }

    @Test
    void noSessionCookieIsIssued() {
        ResponseEntity<String> response =
                restTemplate.getForEntity(url(serverPort, "/api/cv"), String.class);

        assertThat(response.getHeaders().get("Set-Cookie")).isNull();
    }

    private static String url(int port, String path) {
        return "http://localhost:" + port + path;
    }
}
