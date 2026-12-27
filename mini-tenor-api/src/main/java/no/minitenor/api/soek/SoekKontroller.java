package no.minitenor.api.soek;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class SoekKontroller {

    private final SoekTjeneste soekTjeneste;

    public SoekKontroller(SoekTjeneste soekTjeneste) {
        this.soekTjeneste = soekTjeneste;
    }

    @PostMapping("/soek")
    public PersonSoekResultatDto soek(@Valid @RequestBody(required = false) SoekForespoerselDto forespoersel) {
        return soekTjeneste.soek(forespoersel);
    }

    @GetMapping("/personer/{fnr}")
    public PersonSoekTreffDto hentPerson(@PathVariable String fnr) {
        return soekTjeneste.hentPerson(fnr);
    }

    @GetMapping("/organisasjoner/{orgnr}")
    public OrganisasjonDetaljDto hentOrganisasjon(@PathVariable String orgnr) {
        return soekTjeneste.hentOrganisasjon(orgnr);
    }
}
