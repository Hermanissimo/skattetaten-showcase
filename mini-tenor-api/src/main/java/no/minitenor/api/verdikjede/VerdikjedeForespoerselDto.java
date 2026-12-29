package no.minitenor.api.verdikjede;

import jakarta.validation.constraints.Min;

public record VerdikjedeForespoerselDto(
        String fnr,
        String kql,
        @Min(1) int maanedsloenNok) {}
