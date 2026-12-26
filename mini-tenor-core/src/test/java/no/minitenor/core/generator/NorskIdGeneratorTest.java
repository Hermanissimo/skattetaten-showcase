package no.minitenor.core.generator;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Random;
import no.minitenor.core.domene.Kjoenn;
import no.minitenor.core.domene.SyntetiskFoedselsnummer;
import no.minitenor.core.domene.SyntetiskOrganisasjonsnummer;
import org.junit.jupiter.api.Test;

class NorskIdGeneratorTest {

    @Test
    void skalGenerere10000GyldigeSyntetiskeFoedselsnumreUtenEkteMaaneder() {
        Random tilfeldig = new Random(12345L);
        LocalDate[] grenseDatoer = {
            LocalDate.of(1940, 1, 1),
            LocalDate.of(1985, 5, 15),
            LocalDate.of(1999, 12, 31),
            LocalDate.of(2000, 2, 29),
            LocalDate.of(2024, 2, 29),
            LocalDate.of(2020, 12, 24)
        };

        for (int i = 0; i < 10_000; i++) {
            LocalDate dato = grenseDatoer[i % grenseDatoer.length];
            Kjoenn kjoenn = (i % 2 == 0) ? Kjoenn.KVINNE : Kjoenn.MANN;

            SyntetiskFoedselsnummer fnr = NorskIdGenerator.genererFoedselsnummer(dato, kjoenn, tilfeldig);

            assertThat(NorskIdValidator.erGyldigSyntetiskFoedselsnummer(fnr.verdi())).isTrue();
            int syntetiskMaaned = Integer.parseInt(fnr.verdi().substring(2, 4));
            assertThat(syntetiskMaaned).isBetween(81, 92);
            assertThat(NorskIdValidator.trekkUtFoedselsdato(fnr)).isEqualTo(dato);
            assertThat(NorskIdValidator.trekkUtKjoenn(fnr)).isEqualTo(kjoenn);
        }
    }

    @Test
    void skalGenerere1000GyldigeSyntetiskeOrganisasjonsnumre() {
        Random tilfeldig = new Random(54321L);
        for (int i = 0; i < 1_000; i++) {
            SyntetiskOrganisasjonsnummer orgnr = NorskIdGenerator.genererOrganisasjonsnummer(tilfeldig);
            assertThat(NorskIdValidator.erGyldigOrganisasjonsnummer(orgnr.verdi())).isTrue();
            assertThat(orgnr.verdi().charAt(0)).isIn('8', '9');
        }
    }
}
