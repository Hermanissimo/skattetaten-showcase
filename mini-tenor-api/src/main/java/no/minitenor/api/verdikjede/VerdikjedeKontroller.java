package no.minitenor.api.verdikjede;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/verdikjede")
public class VerdikjedeKontroller {

    private final VerdikjedeOrkestrator orkestrator;

    public VerdikjedeKontroller(VerdikjedeOrkestrator orkestrator) {
        this.orkestrator = orkestrator;
    }

    @PostMapping("/simuler")
    public ResponseEntity<VerdikjedeSporDto> simuler(@Valid @RequestBody VerdikjedeForespoerselDto forespoersel) {
        VerdikjedeOrkestrator.OrkestratorResultat resultat = orkestrator.simuler(forespoersel);
        return ResponseEntity.status(resultat.httpStatus()).body(resultat.spor());
    }
}
