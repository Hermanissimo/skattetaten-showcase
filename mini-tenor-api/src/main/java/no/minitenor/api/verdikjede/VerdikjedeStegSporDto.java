package no.minitenor.api.verdikjede;

public record VerdikjedeStegSporDto(
        String tjeneste,
        String endepunkt,
        int httpStatus,
        String status,
        long svartidMs) {}
