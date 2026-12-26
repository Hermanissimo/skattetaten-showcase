package no.minitenor.core.generator;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.stream.Collectors;
import no.minitenor.core.domene.ArbeidsforholdOppfoering;
import no.minitenor.core.domene.OrganisasjonOppfoering;
import no.minitenor.core.domene.PersonOppfoering;
import no.minitenor.core.domene.SyntetiskDatasett;
import org.junit.jupiter.api.Test;

class SyntetiskDataGeneratorTest {

    @Test
    void skalGiIdentiskDatasettMedSammeFroeverdi() {
        SyntetiskDatasett foerste = SyntetiskDataGenerator.genererDatasett(42L, 50);
        SyntetiskDatasett andre = SyntetiskDataGenerator.genererDatasett(42L, 50);
        SyntetiskDatasett annet = SyntetiskDataGenerator.genererDatasett(99L, 50);

        assertThat(foerste).isEqualTo(andre);
        assertThat(foerste).isNotEqualTo(annet);
        assertThat(foerste.personer()).hasSize(50);
        assertThat(foerste.organisasjoner()).isNotEmpty();
    }

    @Test
    void skalSikreReferanseintegritetMellomPersonOrganisasjonOgArbeidsforhold() {
        SyntetiskDatasett datasett = SyntetiskDataGenerator.genererDatasett(42L, 60);

        Set<String> personFnr = datasett.personer().stream()
                .map(p -> p.fnr().verdi())
                .collect(Collectors.toSet());
        Set<String> orgOrgnr = datasett.organisasjoner().stream()
                .map(o -> o.orgnr().verdi())
                .collect(Collectors.toSet());

        assertThat(datasett.arbeidsforhold()).isNotEmpty();
        for (ArbeidsforholdOppfoering af : datasett.arbeidsforhold()) {
            assertThat(personFnr).contains(af.personFnr().verdi());
            assertThat(orgOrgnr).contains(af.arbeidsgiverOrgnr().verdi());
            assertThat(af.aarligInntektNok()).isPositive();
        }
        for (PersonOppfoering p : datasett.personer()) {
            assertThat(p.epost()).endsWith("@syntetisk-eksempel.no");
        }
        for (OrganisasjonOppfoering o : datasett.organisasjoner()) {
            assertThat(o.navn()).contains("Test");
        }
    }
}
