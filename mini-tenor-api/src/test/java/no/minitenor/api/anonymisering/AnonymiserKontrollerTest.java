package no.minitenor.api.anonymisering;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.util.List;
import no.minitenor.api.feil.GlobalFeilhaandterer;
import no.minitenor.core.anonymisering.AnonymiseringSammendrag;
import no.minitenor.core.anonymisering.AnonymisertResultat;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AnonymiserKontroller.class)
@Import(GlobalFeilhaandterer.class)
class AnonymiserKontrollerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnonymiserTjeneste anonymiserTjeneste;

    @Test
    void skalAnonymisereUtenAaLekkeRaaPiiTilLogger() throws Exception {
        Logger rootLogger = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        rootLogger.addAppender(appender);

        try {
            when(anonymiserTjeneste.anonymiser(any()))
                    .thenReturn(new AnonymiseringSammendrag(
                            "v1",
                            1,
                            List.of(new AnonymisertResultat(
                                    "15858512309", "812345672", "Nora", "Hansen",
                                    "nora.hansen.1@syntetisk-eksempel.no", "Storgata 1"))));

            mockMvc.perform(post("/api/v1/anonymiser")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "oppfoeringer": [{
                                        "fnr": "01018012345",
                                        "orgnr": "987654321",
                                        "fornavn": "OlaHemmelig",
                                        "etternavn": "HemmeligEtternavn",
                                        "epost": "ola.hemmelig@eksempel.no",
                                        "gateadresse": "HemmeligGate 99"
                                      }]
                                    }
                                    """))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.unikePersonerBevart").value(1));

            for (ILoggingEvent event : appender.list) {
                assertThat(event.getFormattedMessage())
                        .doesNotContain("OlaHemmelig")
                        .doesNotContain("ola.hemmelig@eksempel.no");
            }
        } finally {
            rootLogger.detachAppender(appender);
        }
    }
}
