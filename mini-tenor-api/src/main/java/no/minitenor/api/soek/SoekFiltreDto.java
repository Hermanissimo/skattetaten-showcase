package no.minitenor.api.soek;

import no.minitenor.core.domene.Kjoenn;
import no.minitenor.core.domene.Sivilstand;

public record SoekFiltreDto(
        Sivilstand sivilstand,
        String kommune,
        Kjoenn kjoenn,
        Boolean ansatt,
        Integer minInntekt,
        Integer maksInntekt) {}
