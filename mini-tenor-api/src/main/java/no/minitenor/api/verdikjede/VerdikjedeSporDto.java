package no.minitenor.api.verdikjede;

import java.util.List;

public record VerdikjedeSporDto(
        String korrelasjonsId,
        String status,
        String personFnr,
        String arbeidsgiverOrgnr,
        Integer beregnetSkattNok,
        List<VerdikjedeStegSporDto> steg) {}
