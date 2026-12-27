package no.minitenor.api.soek;

import java.util.List;

public record PersonSoekResultatDto(
        List<PersonSoekTreffDto> treff,
        long totaltAntall,
        int side,
        int stoerrelse,
        String ekkoKql,
        String curlEksempel) {}
