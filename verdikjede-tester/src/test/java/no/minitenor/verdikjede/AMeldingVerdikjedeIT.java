package no.minitenor.verdikjede;

import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

import no.minitenor.api.soek.PersonSoekResultatDto;
import no.minitenor.api.soek.SoekForespoerselDto;
import no.minitenor.api.verdikjede.VerdikjedeForespoerselDto;
import no.minitenor.api.verdikjede.VerdikjedeSporDto;
import no.minitenor.verdikjede.rammeverk.NedstroemsStubber;
import no.minitenor.verdikjede.rammeverk.VerdikjedeKjoerer;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class AMeldingVerdikjedeIT extends VerdikjedeTestBase {

    @Test
    void skalKjoereKqlSoekTilKomplettAMeldingVerdikjede() {
        VerdikjedeKjoerer.start("KQL-soek til komplett A-melding verdikjede")
                .steg("Finn kvalifiserende syntetisk person via KQL", ctx -> {
                    PersonSoekResultatDto soek = restTemplate.postForObject(
                            "/api/v1/soek",
                            new SoekForespoerselDto("sivilstand:GIFT AND ansatt:true AND inntekt >= 400000", null, 0, 1),
                            PersonSoekResultatDto.class);
                    assertThat(soek).isNotNull();
                    assertThat(soek.treff()).isNotEmpty();
                    ctx.sett("fnr", soek.treff().get(0).fnr());
                })
                .steg("Klargjoer 3 nedstroems mikrotjeneste-stubber", ctx -> {
                    NedstroemsStubber.stubbFolkeregisterBosatt(folkeregisterMock, "0301");
                    NedstroemsStubber.stubbEnhetsregisterStatus(enhetsregisterMock, "AKTIV");
                    NedstroemsStubber.stubbSkatteberegning(skatteberegningMock, 19200);
                })
                .steg("Simuler A-melding verdikjede og verifiser spor", ctx -> {
                    HttpHeaders headers = new HttpHeaders();
                    headers.add("X-Correlation-ID", ctx.korrelasjonsId());
                    ResponseEntity<VerdikjedeSporDto> resp = restTemplate.postForEntity(
                            "/api/v1/verdikjede/simuler",
                            new HttpEntity<>(new VerdikjedeForespoerselDto(ctx.hent("fnr", String.class), null, 60000), headers),
                            VerdikjedeSporDto.class);
                    assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(resp.getBody().status()).isEqualTo("FULLFOERT");
                    assertThat(resp.getBody().beregnetSkattNok()).isEqualTo(19200);
                    NedstroemsStubber.verifiserKorrelasjonsIdPaaTvers(
                            folkeregisterMock, enhetsregisterMock, skatteberegningMock, ctx.korrelasjonsId());
                })
                .utfoer();
    }

    @Test
    void skalStoppeVerdikjedeVedInaktivArbeidsgiver() {
        VerdikjedeKjoerer.start("Inaktiv arbeidsgiver avbryter verdikjede")
                .steg("Stubb Folkeregister og inaktivt Enhetsregister", ctx -> {
                    NedstroemsStubber.stubbFolkeregisterBosatt(folkeregisterMock, "0301");
                    NedstroemsStubber.stubbEnhetsregisterStatus(enhetsregisterMock, "INAKTIV");
                })
                .steg("Utfoer verdikjede og bekreft at Skatteberegning ikke kalles", ctx -> {
                    ResponseEntity<VerdikjedeSporDto> resp = restTemplate.postForEntity(
                            "/api/v1/verdikjede/simuler",
                            new VerdikjedeForespoerselDto(null, "ansatt:true", 50000),
                            VerdikjedeSporDto.class);
                    assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(resp.getBody().status()).isEqualTo("AVBRUTT_INAKTIV_ARBEIDSGIVER");
                    skatteberegningMock.verify(0, postRequestedFor(urlPathEqualTo("/skatteberegning/v1/beregn")));
                })
                .utfoer();
    }

    @Test
    void skalHaandtereNedstroemsUtilgjengelighet() {
        VerdikjedeKjoerer.start("Nedstroems 503-feil haandteres ryddig")
                .steg("Stubb 503 fra Skatteberegning", ctx -> {
                    NedstroemsStubber.stubbFolkeregisterBosatt(folkeregisterMock, "0301");
                    NedstroemsStubber.stubbEnhetsregisterStatus(enhetsregisterMock, "AKTIV");
                    NedstroemsStubber.stubbSkatteberegningUtilgjengelig(skatteberegningMock);
                })
                .steg("Verifiser 502 Bad Gateway og feilspor", ctx -> {
                    ResponseEntity<VerdikjedeSporDto> resp = restTemplate.postForEntity(
                            "/api/v1/verdikjede/simuler",
                            new VerdikjedeForespoerselDto(null, "ansatt:true", 50000),
                            VerdikjedeSporDto.class);
                    assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
                    assertThat(resp.getBody().status()).isEqualTo("FEILET_NEDSTROEMS");
                })
                .utfoer();
    }
}
