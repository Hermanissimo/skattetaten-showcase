package no.minitenor.api.generering;

import no.minitenor.core.domene.SyntetiskDatasett;

public record GenererResponsDto(
        long froeverdi,
        boolean lagretIDatabase,
        SyntetiskDatasett datasett) {}
