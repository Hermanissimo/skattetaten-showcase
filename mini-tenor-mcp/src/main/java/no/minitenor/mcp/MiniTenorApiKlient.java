package no.minitenor.mcp;

import java.util.List;
import java.util.Map;
import no.minitenor.core.anonymisering.AnonymiseringInndata;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class MiniTenorApiKlient {

    private final RestClient restClient;

    public MiniTenorApiKlient(
            RestClient.Builder builder,
            @Value("${minitenor.api-url:http://localhost:8080}") String apiUrl) {
        this.restClient = builder
                .requestFactory(new org.springframework.http.client.SimpleClientHttpRequestFactory())
                .baseUrl(apiUrl)
                .build();
    }

    public String soek(String kql, Integer stoerrelse) {
        int antall = (stoerrelse != null && stoerrelse >= 1 && stoerrelse <= 20) ? stoerrelse : 5;
        return restClient.post()
                .uri("/api/v1/soek")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("kql", kql != null ? kql : "", "side", 0, "stoerrelse", antall))
                .retrieve()
                .body(String.class);
    }

    public String generer(int antall, Long froeverdi) {
        int begrenset = Math.max(1, Math.min(20, antall));
        Map<String, Object> body = (froeverdi != null)
                ? Map.of("antall", begrenset, "froeverdi", froeverdi, "lagre", false)
                : Map.of("antall", begrenset, "lagre", false);
        return restClient.post()
                .uri("/api/v1/generer")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);
    }

    public String anonymiser(List<AnonymiseringInndata> oppfoeringer) {
        return restClient.post()
                .uri("/api/v1/anonymiser")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("oppfoeringer", oppfoeringer))
                .retrieve()
                .body(String.class);
    }

    public String simulerVerdikjede(String fnr, String kql, int maanedsloenNok) {
        return restClient.post()
                .uri("/api/v1/verdikjede/simuler")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "fnr", fnr != null ? fnr : "",
                        "kql", kql != null ? kql : "",
                        "maanedsloenNok", maanedsloenNok))
                .retrieve()
                .body(String.class);
    }
}
