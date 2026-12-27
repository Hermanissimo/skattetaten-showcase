package no.minitenor.api.soek;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import no.minitenor.api.feil.GlobalFeilhaandterer;
import no.minitenor.api.feil.RessursIkkeFunnetUnntak;
import no.minitenor.core.kql.KqlParseUnntak;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SoekKontroller.class)
@Import(GlobalFeilhaandterer.class)
class SoekKontrollerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SoekTjeneste soekTjeneste;

    @Test
    void skalReturnere200VedGyldigSoek() throws Exception {
        when(soekTjeneste.soek(any()))
                .thenReturn(new PersonSoekResultatDto(List.of(), 0, 0, 20, "sivilstand:GIFT", "curl ..."));

        mockMvc.perform(post("/api/v1/soek")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kql\":\"sivilstand:GIFT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ekkoKql").value("sivilstand:GIFT"));
    }

    @Test
    void skalReturnere400ProblemDetailVedUgyldigKql() throws Exception {
        when(soekTjeneste.soek(any()))
                .thenThrow(new KqlParseUnntak("Ukjent felt: 'passord'", 0));

        mockMvc.perform(post("/api/v1/soek")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kql\":\"passord:123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Ugyldig KQL-spoerring"))
                .andExpect(jsonPath("$.posisjon").value(0));
    }

    @Test
    void skalReturnere404NaarPersonIkkeFinnes() throws Exception {
        when(soekTjeneste.hentPerson("15858512309"))
                .thenThrow(new RessursIkkeFunnetUnntak("Fant ikke person 15858512309"));

        mockMvc.perform(get("/api/v1/personer/15858512309"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Ressurs ikke funnet"));
    }
}
