package no.minitenor.api.anonymisering;

import jakarta.validation.Valid;
import no.minitenor.core.anonymisering.AnonymiseringSammendrag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class AnonymiserKontroller {

    private final AnonymiserTjeneste anonymiserTjeneste;

    public AnonymiserKontroller(AnonymiserTjeneste anonymiserTjeneste) {
        this.anonymiserTjeneste = anonymiserTjeneste;
    }

    @PostMapping("/anonymiser")
    public AnonymiseringSammendrag anonymiser(@Valid @RequestBody AnonymiserForespoerselDto forespoersel) {
        return anonymiserTjeneste.anonymiser(forespoersel);
    }
}
