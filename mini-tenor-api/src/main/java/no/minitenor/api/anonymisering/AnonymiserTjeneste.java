package no.minitenor.api.anonymisering;

import no.minitenor.core.anonymisering.AnonymiseringSammendrag;
import no.minitenor.core.anonymisering.DeterministiskAnonymiserer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AnonymiserTjeneste {

    private final DeterministiskAnonymiserer anonymiserer;

    public AnonymiserTjeneste(
            @Value("${minitenor.anonymisering.hemmelig-noekkel}") String hemmeligNoekkel,
            @Value("${minitenor.anonymisering.noekkel-versjon:v1}") String noekkelVersjon) {
        this.anonymiserer = new DeterministiskAnonymiserer(hemmeligNoekkel, noekkelVersjon);
    }

    public AnonymiseringSammendrag anonymiser(AnonymiserForespoerselDto forespoersel) {
        return anonymiserer.anonymiserListe(forespoersel.oppfoeringer());
    }
}
