package no.minitenor.api.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class McpEndepunktIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void skalListeAlle4VerktoeyOgUtfoereSoekOverStatelessMcp() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON, MediaType.TEXT_EVENT_STREAM));

        String listReq = """
                {"jsonrpc":"2.0","id":1,"method":"tools/list","params":{}}
                """;
        ResponseEntity<String> listResp = restTemplate.postForEntity(
                "/mcp", new HttpEntity<>(listReq, headers), String.class);

        assertThat(listResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listResp.getBody())
                .contains("soek_syntetiske_personer")
                .contains("generer_syntetisk_datasett")
                .contains("anonymiser_oppfoeringer")
                .contains("simuler_verdikjede");

        String callReq = """
                {"jsonrpc":"2.0","id":2,"method":"tools/call","params":{"name":"soek_syntetiske_personer","arguments":{"kql":"sivilstand:GIFT","stoerrelse":2}}}
                """;
        ResponseEntity<String> callResp = restTemplate.postForEntity(
                "/mcp", new HttpEntity<>(callReq, headers), String.class);

        assertThat(callResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(callResp.getBody()).contains("totaltAntall");
    }
}
