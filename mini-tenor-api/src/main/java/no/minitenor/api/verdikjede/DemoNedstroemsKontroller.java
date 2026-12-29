package no.minitenor.api.verdikjede;

import java.util.Map;
import no.minitenor.api.soek.OrganisasjonDetaljDto;
import no.minitenor.api.soek.PersonSoekTreffDto;
import no.minitenor.api.soek.SoekTjeneste;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("demo-nedstroems")
@RequestMapping("/internt/demo-domener")
public class DemoNedstroemsKontroller {

    private final SoekTjeneste soekTjeneste;

    public DemoNedstroemsKontroller(SoekTjeneste soekTjeneste) {
        this.soekTjeneste = soekTjeneste;
    }

    @GetMapping("/folkeregister/v1/personer/{fnr}")
    public Map<String, Object> folkeregister(@PathVariable String fnr) {
        PersonSoekTreffDto p = soekTjeneste.hentPerson(fnr);
        return Map.of("status", "BOSATT", "kommunekode", p.kommunekode());
    }

    @GetMapping("/enhetsregister/v1/organisasjoner/{orgnr}")
    public Map<String, Object> enhetsregister(@PathVariable String orgnr) {
        OrganisasjonDetaljDto org = soekTjeneste.hentOrganisasjon(orgnr);
        return Map.of("status", org.status().name(), "navn", org.navn());
    }

    @PostMapping("/skatteberegning/v1/beregn")
    public Map<String, Object> skatteberegning(@RequestBody Map<String, Object> body) {
        int loenn = body.get("maanedsloenNok") instanceof Number n ? n.intValue() : 50000;
        return Map.of("beregnetSkattNok", Math.round(loenn * 0.34));
    }
}
