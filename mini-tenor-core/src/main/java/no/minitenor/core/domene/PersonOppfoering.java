package no.minitenor.core.domene;

import java.time.LocalDate;

public record PersonOppfoering(
        SyntetiskFoedselsnummer fnr,
        String fornavn,
        String etternavn,
        LocalDate foedselsdato,
        Kjoenn kjoenn,
        Sivilstand sivilstand,
        Kommune bostedskommune,
        String gateadresse,
        String epost) {}
