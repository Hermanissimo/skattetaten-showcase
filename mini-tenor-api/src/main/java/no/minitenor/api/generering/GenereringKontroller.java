package no.minitenor.api.generering;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class GenereringKontroller {

    private final GenereringTjeneste genereringTjeneste;

    public GenereringKontroller(GenereringTjeneste genereringTjeneste) {
        this.genereringTjeneste = genereringTjeneste;
    }

    @PostMapping("/generer")
    public GenererResponsDto generer(@Valid @RequestBody GenererForespoerselDto forespoersel) {
        return genereringTjeneste.generer(forespoersel);
    }
}
