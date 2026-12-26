package no.minitenor.core.domene;

import java.util.List;

public record SyntetiskDatasett(
        long froeverdi,
        List<PersonOppfoering> personer,
        List<OrganisasjonOppfoering> organisasjoner,
        List<ArbeidsforholdOppfoering> arbeidsforhold) {}
