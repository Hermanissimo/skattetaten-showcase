package no.minitenor.api.sikkerhet;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestPropertySource(properties = {
        "minitenor.cors.tillatte-opprinnelser=https://hermanissimo.github.io",
        "minitenor.ratelimit.maks-per-minutt=15"
})
class SikkerhetOgObserverbarhetIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @Order(1)
    void skalKunEksponereHealthOgPrometheusMenIkkeEnvEllerBeans() {
        assertThat(restTemplate.getForEntity("/actuator/health", String.class).getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(restTemplate.getForEntity("/actuator/prometheus", String.class).getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(restTemplate.getForEntity("/actuator/env", String.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(restTemplate.getForEntity("/actuator/beans", String.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @Order(2)
    void skalSanereUgyldigKorrelasjonsId() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-Correlation-ID", "ugyldig!med@tegn");
        ResponseEntity<String> respons = restTemplate.exchange(
                "/actuator/health", HttpMethod.GET, new HttpEntity<>(headers), String.class);

        String korrelasjon = respons.getHeaders().getFirst("X-Correlation-ID");
        assertThat(korrelasjon).isNotBlank().doesNotContain("!", "@");
    }

    @Test
    @Order(3)
    void skalTillateKonfigurertCorsOpprinnelseOgAvviseUkjent() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/soek")
                        .header("Origin", "https://hermanissimo.github.io")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.header()
                        .string("Access-Control-Allow-Origin", "https://hermanissimo.github.io"));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/soek")
                        .header("Origin", "https://ondsinnet.example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    @Order(4)
    void skalReturnere429VedOverskridelseAvRateLimit() {
        HttpStatus sisteStatus = HttpStatus.OK;
        for (int i = 0; i < 20; i++) {
            ResponseEntity<String> r = restTemplate.getForEntity("/api/v1/personer/15858599999", String.class);
            sisteStatus = HttpStatus.valueOf(r.getStatusCode().value());
            if (sisteStatus == HttpStatus.TOO_MANY_REQUESTS) {
                assertThat(r.getHeaders().getFirst("Retry-After")).isNotBlank();
                break;
            }
        }
        assertThat(sisteStatus).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
    }
}
