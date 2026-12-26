package no.minitenor.core.domene;

import java.time.LocalDate;

public record ArbeidsforholdOppfoering(
        SyntetiskFoedselsnummer personFnr,
        SyntetiskOrganisasjonsnummer arbeidsgiverOrgnr,
        int aarligInntektNok,
        LocalDate startdato,
        boolean aktiv) {}
