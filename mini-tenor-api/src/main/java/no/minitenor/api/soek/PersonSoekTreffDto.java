package no.minitenor.api.soek;

import java.time.LocalDate;
import java.util.List;
import no.minitenor.core.domene.Kjoenn;
import no.minitenor.core.domene.Organisasjonsstatus;
import no.minitenor.core.domene.Sivilstand;

public record PersonSoekTreffDto(
        String fnr,
        String fornavn,
        String etternavn,
        LocalDate foedselsdato,
        Kjoenn kjoenn,
        Sivilstand sivilstand,
        String kommunekode,
        String kommunenavn,
        String gateadresse,
        String epost,
        List<ArbeidsforholdSammendragDto> arbeidsforhold) {

    public record ArbeidsforholdSammendragDto(
            String arbeidsgiverOrgnr,
            String arbeidsgiverNavn,
            Organisasjonsstatus arbeidsgiverStatus,
            int aarligInntektNok,
            boolean aktiv) {}
}
