package no.minitenor.core.kql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class KqlParserTest {

    @Test
    void skalParseEnkeltUttrykkOgNumeriskSammenligning() {
        KqlUttrykk enkel = KqlParser.parse("sivilstand:GIFT");
        assertThat(enkel).isEqualTo(
                new KqlUttrykk.Sammenligning(KqlFelt.SIVILSTAND, KqlOperator.LIK, "GIFT"));

        KqlUttrykk numerisk = KqlParser.parse("inntekt >= 600000");
        assertThat(numerisk).isEqualTo(
                new KqlUttrykk.Sammenligning(KqlFelt.INNTEKT, KqlOperator.STOERRE_ELLER_LIK, "600000"));
    }

    @Test
    void skalRespekterePresedensMellomNotAndOrOgParenteser() {
        KqlUttrykk uttrykk = KqlParser.parse(
                "(sivilstand:GIFT OR sivilstand:UGIFT) AND NOT kommune:\"Oslo\" AND inntekt > 500000");

        assertThat(uttrykk).isInstanceOf(KqlUttrykk.Og.class);
        KqlUttrykk.Og ytreOg = (KqlUttrykk.Og) uttrykk;
        assertThat(ytreOg.venstre()).isInstanceOf(KqlUttrykk.Og.class);
        assertThat(ytreOg.hoeyre()).isEqualTo(
                new KqlUttrykk.Sammenligning(KqlFelt.INNTEKT, KqlOperator.STOERRE_ENN, "500000"));
    }

    @Test
    void skalAvviseSqlInjeksjonUkjenteFelterOgForDypNesting() {
        assertThatThrownBy(() -> KqlParser.parse("inntekt:1; DROP TABLE personer"))
                .isInstanceOf(KqlParseUnntak.class);

        assertThatThrownBy(() -> KqlParser.parse("passord:abc"))
                .isInstanceOf(KqlParseUnntak.class)
                .hasMessageContaining("Ukjent felt");

        assertThatThrownBy(() -> KqlParser.parse("((((((((((((sivilstand:GIFT))))))))))))"))
                .isInstanceOf(KqlParseUnntak.class);

        assertThatThrownBy(() -> KqlParser.parse("kommune:\"Oslo"))
                .isInstanceOf(KqlParseUnntak.class);

        assertThatThrownBy(() -> KqlParser.parse("   "))
                .isInstanceOf(KqlParseUnntak.class);

        assertThatThrownBy(() -> KqlParser.parse("inntekt > tekst"))
                .isInstanceOf(KqlParseUnntak.class);
    }
}
