package no.minitenor.mcp;

import java.util.List;
import no.minitenor.core.anonymisering.AnonymiseringInndata;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

@Service
public class MiniTenorStdioVerktoey {

    private final MiniTenorApiKlient klient;

    public MiniTenorStdioVerktoey(MiniTenorApiKlient klient) {
        this.klient = klient;
    }

    @McpTool(name = "soek_syntetiske_personer",
            description = "Soek etter syntetiske norske testpersoner med KQL")
    public String soekSyntetiskePersoner(
            @McpToolParam(description = "KQL-spoerring", required = false) String kql,
            @McpToolParam(description = "Maks antall treff (1-20)", required = false) Integer stoerrelse) {
        return klient.soek(kql, stoerrelse);
    }

    @McpTool(name = "generer_syntetisk_datasett",
            description = "Generer syntetiske norske testpersoner uten aa lagre i database")
    public String genererSyntetiskDatasett(
            @McpToolParam(description = "Antall personer (1-20)", required = true) int antall,
            @McpToolParam(description = "Valgfri froeverdi", required = false) Long froeverdi) {
        return klient.generer(antall, froeverdi);
    }

    @McpTool(name = "anonymiser_oppfoeringer",
            description = "Anonymiser PII-oppfoeringer deterministisk med HMAC-SHA256")
    public String anonymiserOppfoeringer(
            @McpToolParam(description = "Liste med oppfoeringer", required = true)
            List<AnonymiseringInndata> oppfoeringer) {
        return klient.anonymiser(oppfoeringer);
    }

    @McpTool(name = "simuler_verdikjede",
            description = "Simuler 3-stegs A-melding verdikjede")
    public String simulerVerdikjede(
            @McpToolParam(description = "Syntetisk foedselsnummer", required = false) String fnr,
            @McpToolParam(description = "KQL-soek hvis fnr ikke oppgis", required = false) String kql,
            @McpToolParam(description = "Maanedsloen i NOK", required = true) int maanedsloenNok) {
        return klient.simulerVerdikjede(fnr, kql, maanedsloenNok);
    }
}
