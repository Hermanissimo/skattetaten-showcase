package no.minitenor.api.mcp;

import java.util.List;
import no.minitenor.api.anonymisering.AnonymiserForespoerselDto;
import no.minitenor.api.anonymisering.AnonymiserTjeneste;
import no.minitenor.api.generering.GenererForespoerselDto;
import no.minitenor.api.generering.GenererResponsDto;
import no.minitenor.api.generering.GenereringTjeneste;
import no.minitenor.api.soek.PersonSoekResultatDto;
import no.minitenor.api.soek.SoekForespoerselDto;
import no.minitenor.api.soek.SoekTjeneste;
import no.minitenor.api.verdikjede.VerdikjedeForespoerselDto;
import no.minitenor.api.verdikjede.VerdikjedeOrkestrator;
import no.minitenor.api.verdikjede.VerdikjedeSporDto;
import no.minitenor.core.anonymisering.AnonymiseringInndata;
import no.minitenor.core.anonymisering.AnonymiseringSammendrag;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

@Service
public class MiniTenorMcpVerktoey {

    private final SoekTjeneste soekTjeneste;
    private final GenereringTjeneste genereringTjeneste;
    private final AnonymiserTjeneste anonymiserTjeneste;
    private final VerdikjedeOrkestrator verdikjedeOrkestrator;

    public MiniTenorMcpVerktoey(
            SoekTjeneste soekTjeneste,
            GenereringTjeneste genereringTjeneste,
            AnonymiserTjeneste anonymiserTjeneste,
            VerdikjedeOrkestrator verdikjedeOrkestrator) {
        this.soekTjeneste = soekTjeneste;
        this.genereringTjeneste = genereringTjeneste;
        this.anonymiserTjeneste = anonymiserTjeneste;
        this.verdikjedeOrkestrator = verdikjedeOrkestrator;
    }

    @McpTool(name = "soek_syntetiske_personer",
            description = "Soek etter syntetiske norske testpersoner med KQL (f.eks. sivilstand:GIFT AND inntekt > 500000)")
    public PersonSoekResultatDto soekSyntetiskePersoner(
            @McpToolParam(description = "KQL-spoerring", required = false) String kql,
            @McpToolParam(description = "Maks antall treff (1-20)", required = false) Integer stoerrelse) {
        int antall = (stoerrelse != null && stoerrelse >= 1 && stoerrelse <= 20) ? stoerrelse : 5;
        return soekTjeneste.soek(new SoekForespoerselDto(kql, null, 0, antall));
    }

    @McpTool(name = "generer_syntetisk_datasett",
            description = "Generer syntetiske norske testpersoner og organisasjoner uten aa lagre i database")
    public GenererResponsDto genererSyntetiskDatasett(
            @McpToolParam(description = "Antall personer (1-20)", required = true) int antall,
            @McpToolParam(description = "Valgfri froeverdi for reproduserbarhet", required = false) Long froeverdi) {
        int begrenset = Math.max(1, Math.min(20, antall));
        return genereringTjeneste.generer(new GenererForespoerselDto(begrenset, froeverdi, false));
    }

    @McpTool(name = "anonymiser_oppfoeringer",
            description = "Anonymiser PII-oppfoeringer deterministisk med HMAC-SHA256 og bevar referanseintegritet")
    public AnonymiseringSammendrag anonymiserOppfoeringer(
            @McpToolParam(description = "Liste med oppfoeringer som skal anonymiseres", required = true)
            List<AnonymiseringInndata> oppfoeringer) {
        return anonymiserTjeneste.anonymiser(new AnonymiserForespoerselDto(oppfoeringer));
    }

    @McpTool(name = "simuler_verdikjede",
            description = "Simuler 3-stegs A-melding verdikjede (Folkeregister -> Enhetsregister -> Skatteberegning)")
    public VerdikjedeSporDto simulerVerdikjede(
            @McpToolParam(description = "Syntetisk foedselsnummer", required = false) String fnr,
            @McpToolParam(description = "KQL-soek hvis fnr ikke oppgis", required = false) String kql,
            @McpToolParam(description = "Maanedsloen i NOK", required = true) int maanedsloenNok) {
        return verdikjedeOrkestrator.simuler(new VerdikjedeForespoerselDto(fnr, kql, maanedsloenNok)).spor();
    }
}
