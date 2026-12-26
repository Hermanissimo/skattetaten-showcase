package no.minitenor.core.domene;

import no.minitenor.core.generator.NorskIdValidator;

public record SyntetiskFoedselsnummer(String verdi) {

    public SyntetiskFoedselsnummer {
        if (!NorskIdValidator.erGyldigSyntetiskFoedselsnummer(verdi)) {
            throw new IllegalArgumentException(
                    "Ugyldig syntetisk foedselsnummer (maa ha +80-maaned og gyldig Mod11): " + verdi);
        }
    }
}
