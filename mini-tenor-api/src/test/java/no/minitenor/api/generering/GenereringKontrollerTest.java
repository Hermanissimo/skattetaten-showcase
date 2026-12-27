package no.minitenor.api.generering;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import no.minitenor.api.feil.DatabaseKapasitetUnntak;
import no.minitenor.api.feil.GlobalFeilhaandterer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(GenereringKontroller.class)
@Import(GlobalFeilhaandterer.class)
class GenereringKontrollerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GenereringTjeneste genereringTjeneste;

    @Test
    void skalReturnere400NaarAntallOverstiger50() throws Exception {
        mockMvc.perform(post("/api/v1/generer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"antall\":51,\"lagre\":false}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void skalReturnere409NaarDatabaseKapasitetErFull() throws Exception {
        when(genereringTjeneste.generer(any()))
                .thenThrow(new DatabaseKapasitetUnntak("Maksgrense paa 1000 personer er naadd"));

        mockMvc.perform(post("/api/v1/generer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"antall\":10,\"lagre\":true}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Databasekapasitet naadd"));
    }
}
