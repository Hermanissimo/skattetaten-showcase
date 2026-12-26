package no.minitenor.core.generator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import no.minitenor.core.domene.Kjoenn;
import no.minitenor.core.domene.SyntetiskFoedselsnummer;
import no.minitenor.core.domene.SyntetiskOrganisasjonsnummer;
import org.junit.jupiter.api.Test;

class NorskIdValidatorTest {

    @Test
    void skalGodkjenneGyldigSyntetiskFoedselsnummerMedPluss80Maaned() {
        // 15.05.1985 -> maaned 05 + 80 = 85 -> 158585 123 k1 k2
        // k1 for 158585123: 1*3 + 5*7 + 8*6 + 5*1 + 8*8 + 5*9 + 1*4 + 2*5 + 3*2 = 3+35+48+5+64+45+4+10+6 = 220 -> 220 % 11 = 0 -> k1 = 0
        // k2 for 1585851230: 1*5 + 5*4 + 8*3 + 5*2 + 8*7 + 5*6 + 1*5 + 2*4 + 3*3 + 0*2 = 5+20+24+10+56+30+5+8+9+0 = 167 -> 167 % 11 = 2 -> k2 = 9
        String fnr = "15858512309";
        assertThat(NorskIdValidator.erGyldigSyntetiskFoedselsnummer(fnr)).isTrue();

        SyntetiskFoedselsnummer verdi = new SyntetiskFoedselsnummer(fnr);
        assertThat(NorskIdValidator.trekkUtFoedselsdato(verdi)).isEqualTo(LocalDate.of(1985, 5, 15));
        assertThat(NorskIdValidator.trekkUtKjoenn(verdi)).isEqualTo(Kjoenn.MANN);
    }

    @Test
    void skalAvviseEkteFoedselsnummerMedVanligMaaned01Til12() {
        // Maaned 05 uten +80 skal alltid avvises
        assertThat(NorskIdValidator.erGyldigSyntetiskFoedselsnummer("15058512309")).isFalse();
        assertThatThrownBy(() -> new SyntetiskFoedselsnummer("15058512309"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void skalAvviseFeilMod11KontrollsifferK1OgK2() {
        assertThat(NorskIdValidator.erGyldigSyntetiskFoedselsnummer("15858512319")).isFalse();
        assertThat(NorskIdValidator.erGyldigSyntetiskFoedselsnummer("15858512308")).isFalse();
        assertThat(NorskIdValidator.erGyldigSyntetiskFoedselsnummer("123")).isFalse();
        assertThat(NorskIdValidator.erGyldigSyntetiskFoedselsnummer(null)).isFalse();
    }

    @Test
    void skalHaandtereSkuddaar29FebruarOgAvviseIkkeSkuddaar() {
        // 29.02.2001 (ikke skuddaar) -> maaned 82, aar 01, individ 501 (2000-tallet)
        assertThat(NorskIdValidator.erGyldigSyntetiskFoedselsnummer("29820150100")).isFalse();
    }

    @Test
    void skalGodkjenneOgAvviseOrganisasjonsnummerMedMod11() {
        // 81234567: 8*3 + 1*2 + 2*7 + 3*6 + 4*5 + 5*4 + 6*3 + 7*2 = 24+2+14+18+20+20+18+14 = 130 -> 130 % 11 = 9 -> k = 2
        assertThat(NorskIdValidator.erGyldigOrganisasjonsnummer("812345672")).isTrue();
        assertThat(new SyntetiskOrganisasjonsnummer("812345672").verdi()).isEqualTo("812345672");

        // Feil kontrollsiffer
        assertThat(NorskIdValidator.erGyldigOrganisasjonsnummer("812345673")).isFalse();
        // Starter ikke med 8 eller 9
        assertThat(NorskIdValidator.erGyldigOrganisasjonsnummer("712345670")).isFalse();
        assertThatThrownBy(() -> new SyntetiskOrganisasjonsnummer("712345670"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
