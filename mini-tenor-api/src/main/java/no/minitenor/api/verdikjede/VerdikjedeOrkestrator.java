package no.minitenor.api.verdikjede;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import no.minitenor.api.feil.RessursIkkeFunnetUnntak;
import no.minitenor.api.observerbarhet.KorrelasjonsIdFilter;
import no.minitenor.api.observerbarhet.MiniTenorMetrikker;
import no.minitenor.api.soek.PersonSoekResultatDto;
import no.minitenor.api.soek.PersonSoekTreffDto;
import no.minitenor.api.soek.SoekForespoerselDto;
import no.minitenor.api.soek.SoekTjeneste;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Service
public class VerdikjedeOrkestrator {

    private final SoekTjeneste soekTjeneste;
    private final RestClient restClient;
    private final MiniTenorMetrikker metrikker;
    private final String folkeregisterUrl;
    private final String enhetsregisterUrl;
    private final String skatteberegningUrl;

    public VerdikjedeOrkestrator(
            SoekTjeneste soekTjeneste,
            RestClient nedstroemsRestClient,
            MiniTenorMetrikker metrikker,
            @Value("${minitenor.nedstroems.folkeregister-url:http://localhost:8080/internt/demo-domener}")
            String folkeregisterUrl,
            @Value("${minitenor.nedstroems.enhetsregister-url:http://localhost:8080/internt/demo-domener}")
            String enhetsregisterUrl,
            @Value("${minitenor.nedstroems.skatteberegning-url:http://localhost:8080/internt/demo-domener}")
            String skatteberegningUrl) {
        this.soekTjeneste = soekTjeneste;
        this.restClient = nedstroemsRestClient;
        this.metrikker = metrikker;
        this.folkeregisterUrl = folkeregisterUrl;
        this.enhetsregisterUrl = enhetsregisterUrl;
        this.skatteberegningUrl = skatteberegningUrl;
    }

    public record OrkestratorResultat(HttpStatus httpStatus, VerdikjedeSporDto spor) {}

    public OrkestratorResultat simuler(VerdikjedeForespoerselDto forespoersel) {
        String korrelasjonsId = MDC.get(KorrelasjonsIdFilter.MDC_NOEKKEL);
        PersonSoekTreffDto person = finnPerson(forespoersel);
        String orgnr = person.arbeidsforhold().stream()
                .findFirst()
                .map(PersonSoekTreffDto.ArbeidsforholdSammendragDto::arbeidsgiverOrgnr)
                .orElseThrow(() -> new RessursIkkeFunnetUnntak(
                        "Person " + person.fnr() + " mangler arbeidsforhold for A-melding"));

        List<VerdikjedeStegSporDto> steg = new ArrayList<>();

        // Steg 1: Folkeregister
        long t1 = System.currentTimeMillis();
        try {
            ResponseEntity<Map> frResp = restClient.get()
                    .uri(folkeregisterUrl + "/folkeregister/v1/personer/{fnr}", person.fnr())
                    .retrieve()
                    .toEntity(Map.class);
            steg.add(new VerdikjedeStegSporDto(
                    "Folkeregister", "/folkeregister/v1/personer/" + person.fnr(),
                    frResp.getStatusCode().value(), "OK", System.currentTimeMillis() - t1));
        } catch (RestClientResponseException e) {
            steg.add(new VerdikjedeStegSporDto(
                    "Folkeregister", "/folkeregister/v1/personer/" + person.fnr(),
                    e.getStatusCode().value(), "FEILET", System.currentTimeMillis() - t1));
            metrikker.markerVerdikjedeFeilet();
            return new OrkestratorResultat(
                    HttpStatus.BAD_GATEWAY,
                    new VerdikjedeSporDto(korrelasjonsId, "FEILET_NEDSTROEMS", person.fnr(), orgnr, null, steg));
        } catch (RestClientException e) {
            steg.add(new VerdikjedeStegSporDto(
                    "Folkeregister", "/folkeregister/v1/personer/" + person.fnr(),
                    503, "FEILET", System.currentTimeMillis() - t1));
            metrikker.markerVerdikjedeFeilet();
            return new OrkestratorResultat(
                    HttpStatus.BAD_GATEWAY,
                    new VerdikjedeSporDto(korrelasjonsId, "FEILET_NEDSTROEMS", person.fnr(), orgnr, null, steg));
        }

        // Steg 2: Enhetsregister
        long t2 = System.currentTimeMillis();
        try {
            ResponseEntity<Map> erResp = restClient.get()
                    .uri(enhetsregisterUrl + "/enhetsregister/v1/organisasjoner/{orgnr}", orgnr)
                    .retrieve()
                    .toEntity(Map.class);
            Object orgStatus = erResp.getBody() != null ? erResp.getBody().get("status") : null;
            if (!"AKTIV".equals(String.valueOf(orgStatus))) {
                steg.add(new VerdikjedeStegSporDto(
                        "Enhetsregister", "/enhetsregister/v1/organisasjoner/" + orgnr,
                        erResp.getStatusCode().value(), "INAKTIV", System.currentTimeMillis() - t2));
                metrikker.markerVerdikjedeFeilet();
                return new OrkestratorResultat(
                        HttpStatus.OK,
                        new VerdikjedeSporDto(
                                korrelasjonsId, "AVBRUTT_INAKTIV_ARBEIDSGIVER", person.fnr(), orgnr, null, steg));
            }
            steg.add(new VerdikjedeStegSporDto(
                    "Enhetsregister", "/enhetsregister/v1/organisasjoner/" + orgnr,
                    erResp.getStatusCode().value(), "OK", System.currentTimeMillis() - t2));
        } catch (RestClientResponseException e) {
            steg.add(new VerdikjedeStegSporDto(
                    "Enhetsregister", "/enhetsregister/v1/organisasjoner/" + orgnr,
                    e.getStatusCode().value(), "FEILET", System.currentTimeMillis() - t2));
            metrikker.markerVerdikjedeFeilet();
            return new OrkestratorResultat(
                    HttpStatus.BAD_GATEWAY,
                    new VerdikjedeSporDto(korrelasjonsId, "FEILET_NEDSTROEMS", person.fnr(), orgnr, null, steg));
        }

        // Steg 3: Skatteberegning
        long t3 = System.currentTimeMillis();
        try {
            ResponseEntity<Map> sbResp = restClient.post()
                    .uri(skatteberegningUrl + "/skatteberegning/v1/beregn")
                    .body(Map.of(
                            "fnr", person.fnr(),
                            "arbeidsgiverOrgnr", orgnr,
                            "maanedsloenNok", forespoersel.maanedsloenNok()))
                    .retrieve()
                    .toEntity(Map.class);
            Integer beregnetSkatt = sbResp.getBody() != null && sbResp.getBody().get("beregnetSkattNok") instanceof Number n
                    ? n.intValue()
                    : (int) Math.round(forespoersel.maanedsloenNok() * 0.32);
            steg.add(new VerdikjedeStegSporDto(
                    "Skatteberegning", "/skatteberegning/v1/beregn",
                    sbResp.getStatusCode().value(), "OK", System.currentTimeMillis() - t3));
            metrikker.markerVerdikjedeFullfoert();
            return new OrkestratorResultat(
                    HttpStatus.OK,
                    new VerdikjedeSporDto(korrelasjonsId, "FULLFOERT", person.fnr(), orgnr, beregnetSkatt, steg));
        } catch (RestClientResponseException e) {
            steg.add(new VerdikjedeStegSporDto(
                    "Skatteberegning", "/skatteberegning/v1/beregn",
                    e.getStatusCode().value(), "FEILET", System.currentTimeMillis() - t3));
            metrikker.markerVerdikjedeFeilet();
            return new OrkestratorResultat(
                    HttpStatus.BAD_GATEWAY,
                    new VerdikjedeSporDto(korrelasjonsId, "FEILET_NEDSTROEMS", person.fnr(), orgnr, null, steg));
        }
    }

    private PersonSoekTreffDto finnPerson(VerdikjedeForespoerselDto forespoersel) {
        if (forespoersel.fnr() != null && !forespoersel.fnr().isBlank()) {
            return soekTjeneste.hentPerson(forespoersel.fnr());
        }
        String kql = (forespoersel.kql() != null && !forespoersel.kql().isBlank())
                ? forespoersel.kql()
                : "ansatt:true";
        PersonSoekResultatDto res = soekTjeneste.soek(new SoekForespoerselDto(kql, null, 0, 1));
        if (res.treff().isEmpty()) {
            throw new RessursIkkeFunnetUnntak("Fant ingen person som matcher verdikjede-soek");
        }
        return res.treff().get(0);
    }
}
