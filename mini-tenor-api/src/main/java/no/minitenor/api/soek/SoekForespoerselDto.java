package no.minitenor.api.soek;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record SoekForespoerselDto(
        String kql,
        SoekFiltreDto filtre,
        @Min(0) Integer side,
        @Min(1) @Max(50) Integer stoerrelse) {}
