package no.minitenor.verdikjede;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import no.minitenor.api.MiniTenorApiApplikasjon;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(classes = MiniTenorApiApplikasjon.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class VerdikjedeTestBase {

    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        postgres.start();
    }

    @RegisterExtension
    protected static WireMockExtension folkeregisterMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @RegisterExtension
    protected static WireMockExtension enhetsregisterMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @RegisterExtension
    protected static WireMockExtension skatteberegningMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @DynamicPropertySource
    static void konfigurerNedstroems(DynamicPropertyRegistry registry) {
        registry.add("minitenor.nedstroems.folkeregister-url", folkeregisterMock::baseUrl);
        registry.add("minitenor.nedstroems.enhetsregister-url", enhetsregisterMock::baseUrl);
        registry.add("minitenor.nedstroems.skatteberegning-url", skatteberegningMock::baseUrl);
    }

    @Autowired
    protected TestRestTemplate restTemplate;

    @BeforeEach
    void nullstillStubber() {
        folkeregisterMock.resetAll();
        enhetsregisterMock.resetAll();
        skatteberegningMock.resetAll();
    }
}
