package no.minitenor.core.kql;

import java.util.Arrays;
import no.minitenor.core.domene.Kjoenn;
import no.minitenor.core.domene.Organisasjonsstatus;
import no.minitenor.core.domene.Sivilstand;

public enum KqlFelt {
    SIVILSTAND("sivilstand", Type.TEKST),
    KOMMUNE("kommune", Type.TEKST),
    KOMMUNEKODE("kommunekode", Type.TEKST),
    KJOENN("kjoenn", Type.TEKST),
    ALDER("alder", Type.HELTALL),
    FOEDSELSAAR("foedselsaar", Type.HELTALL),
    ANSATT("ansatt", Type.BOOLSK),
    INNTEKT("inntekt", Type.HELTALL),
    NAERINGSKODE("naeringskode", Type.TEKST),
    ORG_STATUS("orgStatus", Type.TEKST);

    public enum Type {
        TEKST,
        HELTALL,
        BOOLSK
    }

    private final String kqlNavn;
    private final Type type;

    KqlFelt(String kqlNavn, Type type) {
        this.kqlNavn = kqlNavn;
        this.type = type;
    }

    public String kqlNavn() {
        return kqlNavn;
    }

    public Type type() {
        return type;
    }

    public static KqlFelt fraNavn(String navn, int posisjon) {
        return Arrays.stream(values())
                .filter(f -> f.kqlNavn.equals(navn))
                .findFirst()
                .orElseThrow(() -> new KqlParseUnntak("Ukjent felt: '" + navn + "'", posisjon));
    }

    public void validerVerdi(String verdi, KqlOperator operator, int posisjon) {
        switch (type) {
            case HELTALL -> {
                try {
                    Integer.parseInt(verdi);
                } catch (NumberFormatException e) {
                    throw new KqlParseUnntak(
                            "Feltet '" + kqlNavn + "' krever et heltall, fikk '" + verdi + "'", posisjon);
                }
            }
            case BOOLSK -> {
                if (operator != KqlOperator.LIK && operator != KqlOperator.ULIK) {
                    throw new KqlParseUnntak(
                            "Feltet '" + kqlNavn + "' stoetter kun : / = / !=", posisjon);
                }
                if (!"true".equalsIgnoreCase(verdi) && !"false".equalsIgnoreCase(verdi)) {
                    throw new KqlParseUnntak(
                            "Feltet '" + kqlNavn + "' krever 'true' eller 'false', fikk '" + verdi + "'", posisjon);
                }
            }
            case TEKST -> {
                if (operator != KqlOperator.LIK && operator != KqlOperator.ULIK) {
                    throw new KqlParseUnntak(
                            "Tekstfeltet '" + kqlNavn + "' stoetter kun : / = / !=", posisjon);
                }
                validerEnumHvisAktuelt(verdi, posisjon);
            }
        }
    }

    private void validerEnumHvisAktuelt(String verdi, int posisjon) {
        if (this == SIVILSTAND) {
            try {
                Sivilstand.valueOf(verdi.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new KqlParseUnntak("Ugyldig sivilstand: '" + verdi + "'", posisjon);
            }
        } else if (this == KJOENN) {
            try {
                Kjoenn.valueOf(verdi.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new KqlParseUnntak("Ugyldig kjoenn: '" + verdi + "'", posisjon);
            }
        } else if (this == ORG_STATUS) {
            try {
                Organisasjonsstatus.valueOf(verdi.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new KqlParseUnntak("Ugyldig orgStatus: '" + verdi + "'", posisjon);
            }
        }
    }
}
