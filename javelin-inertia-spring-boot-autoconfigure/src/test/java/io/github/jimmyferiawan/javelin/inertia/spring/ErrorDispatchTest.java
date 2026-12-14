package io.github.jimmyferiawan.javelin.inertia.spring;

import io.github.jimmyferiawan.javelin.inertia.InertiaHeaders;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Runs on a real container, because an error dispatch (forward to {@code /error}) only happens
 * there. Regression: the filter used to skip error dispatches, so an error page that renders a
 * page or reads a shared prop threw "No Inertia context is bound" and answered 500.
 */
@SpringBootTest(classes = TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ErrorDispatchTest {

    @Autowired
    private TestRestTemplate rest;

    @Test
    void errorDispatchBindsAContextAndKeepsTheRequestedUrl() {
        ResponseEntity<String> response = rest.getForEntity("/boom", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).contains("Errors/Status");
        assertThat(response.getBody()).contains("\"app\":\"shared\"");
        assertThat(response.getBody()).contains("\"url\":\"/boom\"");
    }

    @Test
    void errorDispatchAnswersJsonForInertiaVisits() {
        HttpHeaders headers = new HttpHeaders();
        headers.set(InertiaHeaders.INERTIA, "true");

        ResponseEntity<String> response = rest.exchange("/boom", HttpMethod.GET,
                new HttpEntity<>(headers), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).contains("\"component\":\"Errors/Status\"");
        assertThat(response.getBody()).contains("\"url\":\"/boom\"");
    }
}
