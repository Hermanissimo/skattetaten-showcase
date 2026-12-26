package no.minitenor.core.domene;

import no.minitenor.core.generator.NorskIdValidator;

public record SyntetiskOrganisasjonsnummer(String verdi) {

    public SyntetiskOrganisasjonsnummer {
        if (!NorskIdValidator.erGyldigOrganisasjonsnummer(verdi)) {
            throw new IllegalArgumentException(
                    "Ugyldig syntetisk organisasjonsnummer (maa starte med 8/9 og ha gyldig Mod11): " + verdi);
        }
    }
}
