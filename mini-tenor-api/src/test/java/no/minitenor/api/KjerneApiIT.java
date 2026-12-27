package no.minitenor.api;

import static org.assertj.core.api.Assertions.assertThat;

import no.minitenor.api.generering.GenererForespoerselDto;
import no.minitenor.api.generering.GenererResponsDto;
import no.minitenor.api.repository.PersonRepository;
import no.minitenor.api.soek.PersonSoekResultatDto;
import no.minitenor.api.soek.PersonSoekTreffDto;
import no.minitenor.api.soek.SoekFiltreDto;
import no.minitenor.api.soek.SoekForespoerselDto;
import no.minitenor.core.domene.Sivilstand;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class KjerneApiIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private PersonRepository personRepository;

    @Test
    void skalHaFlywaySkjemaOg150SyntetiskePersonerVedOppstart() {
        assertThat(personRepository.count()).isEqualTo(150L);
    }

    @Test
    void skalSoekeMedKqlOgStrukturerteFiltreMotEktePostgres() {
        SoekForespoerselDto forespoersel = new SoekForespoerselDto(
                "sivilstand:GIFT AND ansatt:true AND inntekt >= 400000",
                new SoekFiltreDto(Sivilstand.GIFT, null, null, true, null, null),
                0,
                10);

        ResponseEntity<PersonSoekResultatDto> respons =
                restTemplate.postForEntity("/api/v1/soek", forespoersel, PersonSoekResultatDto.class);

        assertThat(respons.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respons.getBody()).isNotNull();
        assertThat(respons.getBody().treff()).isNotEmpty();
        assertThat(respons.getBody().treff())
                .allMatch(p -> p.sivilstand() == Sivilstand.GIFT && !p.arbeidsforhold().isEmpty());
    }

    @Test
    void skalAvviseSqlInjeksjonOgBevareAlleRader() {
        SoekForespoerselDto ondsinnet = new SoekForespoerselDto(
                "inntekt:1; DROP TABLE personer", null, 0, 10);

        ResponseEntity<String> respons =
                restTemplate.postForEntity("/api/v1/soek", ondsinnet, String.class);

        assertThat(respons.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(personRepository.count()).isEqualTo(150L);
    }

    @Test
    void skalHenteEnkeltPersonOgReturnere404ForUkjent() {
        PersonSoekResultatDto soek = restTemplate.postForObject(
                "/api/v1/soek", new SoekForespoerselDto(null, null, 0, 1), PersonSoekResultatDto.class);
        String fnr = soek.treff().get(0).fnr();

        ResponseEntity<PersonSoekTreffDto> funnet =
                restTemplate.getForEntity("/api/v1/personer/" + fnr, PersonSoekTreffDto.class);
        assertThat(funnet.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(funnet.getBody().fnr()).isEqualTo(fnr);

        ResponseEntity<String> ikkeFunnet =
                restTemplate.getForEntity("/api/v1/personer/15858599999", String.class);
        assertThat(ikkeFunnet.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void skalGenerereUtenAaLagreOgEksponereOpenApi() {
        long foer = personRepository.count();
        ResponseEntity<GenererResponsDto> respons = restTemplate.postForEntity(
                "/api/v1/generer", new GenererForespoerselDto(5, 77L, false), GenererResponsDto.class);

        assertThat(respons.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respons.getBody().lagretIDatabase()).isFalse();
        assertThat(respons.getBody().datasett().personer()).hasSize(5);
        assertThat(personRepository.count()).isEqualTo(foer);

        ResponseEntity<String> openApi = restTemplate.getForEntity("/v3/api-docs", String.class);
        assertThat(openApi.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(openApi.getBody()).contains("Mini-Tenor API");
    }
}
