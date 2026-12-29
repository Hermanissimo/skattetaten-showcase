package no.minitenor.api.verdikjede;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import no.minitenor.api.soek.PersonSoekResultatDto;
import no.minitenor.api.soek.SoekForespoerselDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class VerdikjedeOrkestratorIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @DynamicPropertySource
    static void konfigurerNedstroems(DynamicPropertyRegistry registry) {
        registry.add("minitenor.nedstroems.folkeregister-url", wireMock::baseUrl);
        registry.add("minitenor.nedstroems.enhetsregister-url", wireMock::baseUrl);
        registry.add("minitenor.nedstroems.skatteberegning-url", wireMock::baseUrl);
    }

    @Autowired
    private TestRestTemplate restTemplate;

    private String ansattFnr;

    @BeforeEach
    void oppsett() {
        wireMock.resetAll();
        PersonSoekResultatDto soek = restTemplate.postForObject(
                "/api/v1/soek", new SoekForespoerselDto("ansatt:true", null, 0, 1), PersonSoekResultatDto.class);
        ansattFnr = soek.treff().get(0).fnr();
    }

    @Test
    void skalKjoereKomplettVerdikjedeOgViderefoereKorrelasjonsId() {
        wireMock.stubFor(get(urlPathMatching("/folkeregister/v1/personer/.*"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"status\":\"BOSATT\",\"kommunekode\":\"0301\"}")));
        wireMock.stubFor(get(urlPathMatching("/enhetsregister/v1/organisasjoner/.*"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"status\":\"AKTIV\"}")));
        wireMock.stubFor(post(urlPathEqualTo("/skatteberegning/v1/beregn"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"beregnetSkattNok\":18500}")));

        HttpHeaders headers = new HttpHeaders();
        headers.add("X-Correlation-ID", "test-korrelasjon-123");
        HttpEntity<VerdikjedeForespoerselDto> entity = new HttpEntity<>(
                new VerdikjedeForespoerselDto(ansattFnr, null, 55000), headers);

        ResponseEntity<VerdikjedeSporDto> respons = restTemplate.postForEntity(
                "/api/v1/verdikjede/simuler", entity, VerdikjedeSporDto.class);

        assertThat(respons.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respons.getHeaders().getFirst("X-Correlation-ID")).isEqualTo("test-korrelasjon-123");
        assertThat(respons.getBody().status()).isEqualTo("FULLFOERT");
        assertThat(respons.getBody().beregnetSkattNok()).isEqualTo(18500);
        assertThat(respons.getBody().steg()).hasSize(3);

        wireMock.verify(getRequestedFor(urlPathMatching("/folkeregister/v1/personer/.*"))
                .withHeader("X-Correlation-ID", equalTo("test-korrelasjon-123")));
        wireMock.verify(getRequestedFor(urlPathMatching("/enhetsregister/v1/organisasjoner/.*"))
                .withHeader("X-Correlation-ID", equalTo("test-korrelasjon-123")));
        wireMock.verify(postRequestedFor(urlPathEqualTo("/skatteberegning/v1/beregn"))
                .withHeader("X-Correlation-ID", equalTo("test-korrelasjon-123")));
    }

    @Test
    void skalStoppeFoerSkatteberegningNaarArbeidsgiverErInaktiv() {
        wireMock.stubFor(get(urlPathMatching("/folkeregister/v1/personer/.*"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"status\":\"BOSATT\",\"kommunekode\":\"0301\"}")));
        wireMock.stubFor(get(urlPathMatching("/enhetsregister/v1/organisasjoner/.*"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"status\":\"INAKTIV\"}")));

        ResponseEntity<VerdikjedeSporDto> respons = restTemplate.postForEntity(
                "/api/v1/verdikjede/simuler",
                new VerdikjedeForespoerselDto(ansattFnr, null, 50000),
                VerdikjedeSporDto.class);

        assertThat(respons.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respons.getBody().status()).isEqualTo("AVBRUTT_INAKTIV_ARBEIDSGIVER");
        assertThat(respons.getBody().beregnetSkattNok()).isNull();
        wireMock.verify(0, postRequestedFor(urlPathEqualTo("/skatteberegning/v1/beregn")));
    }

    @Test
    void skalHaandtereNedstroems503RyddigUtenStacktrace() {
        wireMock.stubFor(get(urlPathMatching("/folkeregister/v1/personer/.*"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"status\":\"BOSATT\",\"kommunekode\":\"0301\"}")));
        wireMock.stubFor(get(urlPathMatching("/enhetsregister/v1/organisasjoner/.*"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"status\":\"AKTIV\"}")));
        wireMock.stubFor(post(urlPathEqualTo("/skatteberegning/v1/beregn"))
                .willReturn(aResponse().withStatus(503)));

        ResponseEntity<VerdikjedeSporDto> respons = restTemplate.postForEntity(
                "/api/v1/verdikjede/simuler",
                new VerdikjedeForespoerselDto(ansattFnr, null, 50000),
                VerdikjedeSporDto.class);

        assertThat(respons.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        assertThat(respons.getBody().status()).isEqualTo("FEILET_NEDSTROEMS");
    }
}
