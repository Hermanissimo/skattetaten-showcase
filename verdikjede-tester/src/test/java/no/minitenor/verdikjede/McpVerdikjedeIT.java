package no.minitenor.verdikjede;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import no.minitenor.verdikjede.rammeverk.VerdikjedeKjoerer;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

class McpVerdikjedeIT extends VerdikjedeTestBase {

    @Test
    void skalVerifisereMcpVerktoeyMotLiveTestcontainersDatabase() {
        VerdikjedeKjoerer.start("MCP /mcp E2E-verifisering")
                .steg("Kall tools/call for anonymiser_oppfoeringer via /mcp", ctx -> {
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.setAccept(List.of(MediaType.APPLICATION_JSON, MediaType.TEXT_EVENT_STREAM));

                    String req = """
                            {"jsonrpc":"2.0","id":10,"method":"tools/call","params":{"name":"generer_syntetisk_datasett","arguments":{"antall":2,"froeverdi":42}}}
                            """;
                    ResponseEntity<String> resp = restTemplate.postForEntity(
                            "/mcp", new HttpEntity<>(req, headers), String.class);
                    assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(resp.getBody()).contains("lagretIDatabase");
                })
                .utfoer();
    }
}
