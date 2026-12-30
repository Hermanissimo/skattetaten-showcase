package no.minitenor.mcp;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import java.util.List;
import no.minitenor.core.anonymisering.AnonymiseringInndata;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.web.client.RestClient;

class MiniTenorApiKlientTest {

    @RegisterExtension
    static WireMockExtension apiMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @Test
    void skalKalleAlle4EndepunkterViaStdioVerktoey() {
        apiMock.stubFor(post(urlPathEqualTo("/api/v1/soek"))
                .willReturn(aResponse().withBody("{\"totaltAntall\":1}")));
        apiMock.stubFor(post(urlPathEqualTo("/api/v1/generer"))
                .willReturn(aResponse().withBody("{\"lagretIDatabase\":false}")));
        apiMock.stubFor(post(urlPathEqualTo("/api/v1/anonymiser"))
                .willReturn(aResponse().withBody("{\"unikePersonerBevart\":1}")));
        apiMock.stubFor(post(urlPathEqualTo("/api/v1/verdikjede/simuler"))
                .willReturn(aResponse().withBody("{\"status\":\"FULLFOERT\"}")));

        MiniTenorApiKlient klient = new MiniTenorApiKlient(RestClient.builder(), apiMock.baseUrl());
        MiniTenorStdioVerktoey verktoey = new MiniTenorStdioVerktoey(klient);

        assertThat(verktoey.soekSyntetiskePersoner("sivilstand:GIFT", 2)).contains("totaltAntall");
        assertThat(verktoey.genererSyntetiskDatasett(3, 42L)).contains("lagretIDatabase");
        assertThat(verktoey.anonymiserOppfoeringer(List.of(
                new AnonymiseringInndata("01018012345", null, "Ola", "Nordmann", "ola@test.no", "Gate 1"))))
                .contains("unikePersonerBevart");
        assertThat(verktoey.simulerVerdikjede("15858512309", null, 50000)).contains("FULLFOERT");

        apiMock.verify(1, postRequestedFor(urlPathEqualTo("/api/v1/soek")));
        apiMock.verify(1, postRequestedFor(urlPathEqualTo("/api/v1/generer")));
        apiMock.verify(1, postRequestedFor(urlPathEqualTo("/api/v1/anonymiser")));
        apiMock.verify(1, postRequestedFor(urlPathEqualTo("/api/v1/verdikjede/simuler")));
    }
}
