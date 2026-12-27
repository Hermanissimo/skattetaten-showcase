package no.minitenor.api.generering;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record GenererForespoerselDto(
        @Min(1) @Max(50) int antall,
        Long froeverdi,
        boolean lagre) {}
