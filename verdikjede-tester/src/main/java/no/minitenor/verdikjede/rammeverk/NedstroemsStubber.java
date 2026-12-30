package no.minitenor.verdikjede.rammeverk;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

public final class NedstroemsStubber {

    private NedstroemsStubber() {
    }

    public static void stubbFolkeregisterBosatt(WireMockExtension server, String kommunekode) {
        server.stubFor(get(urlPathMatching("/folkeregister/v1/personer/.*"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"status\":\"BOSATT\",\"kommunekode\":\"" + kommunekode + "\"}")));
    }

    public static void stubbEnhetsregisterStatus(WireMockExtension server, String status) {
        server.stubFor(get(urlPathMatching("/enhetsregister/v1/organisasjoner/.*"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"status\":\"" + status + "\"}")));
    }

    public static void stubbSkatteberegning(WireMockExtension server, int beregnetSkattNok) {
        server.stubFor(post(urlPathEqualTo("/skatteberegning/v1/beregn"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"beregnetSkattNok\":" + beregnetSkattNok + "}")));
    }

    public static void stubbSkatteberegningUtilgjengelig(WireMockExtension server) {
        server.stubFor(post(urlPathEqualTo("/skatteberegning/v1/beregn"))
                .willReturn(aResponse().withStatus(503)));
    }

    public static void verifiserKorrelasjonsIdPaaTvers(
            WireMockExtension folkeregister,
            WireMockExtension enhetsregister,
            WireMockExtension skatteberegning,
            String korrelasjonsId) {
        folkeregister.verify(1, getRequestedFor(urlPathMatching("/folkeregister/v1/personer/.*"))
                .withHeader("X-Correlation-ID", equalTo(korrelasjonsId)));
        enhetsregister.verify(1, getRequestedFor(urlPathMatching("/enhetsregister/v1/organisasjoner/.*"))
                .withHeader("X-Correlation-ID", equalTo(korrelasjonsId)));
        skatteberegning.verify(1, postRequestedFor(urlPathEqualTo("/skatteberegning/v1/beregn"))
                .withHeader("X-Correlation-ID", equalTo(korrelasjonsId)));
    }
}
