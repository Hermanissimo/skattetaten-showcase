package no.minitenor.api.soek;

import no.minitenor.core.domene.Organisasjonsstatus;

public record OrganisasjonDetaljDto(
        String orgnr,
        String navn,
        String naeringskode,
        Organisasjonsstatus status,
        String kommunekode,
        String kommunenavn) {}
