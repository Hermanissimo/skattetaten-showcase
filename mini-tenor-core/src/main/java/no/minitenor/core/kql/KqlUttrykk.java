package no.minitenor.core.kql;

public sealed interface KqlUttrykk
        permits KqlUttrykk.Sammenligning, KqlUttrykk.Og, KqlUttrykk.Eller, KqlUttrykk.Ikke {

    record Sammenligning(KqlFelt felt, KqlOperator operator, String verdi) implements KqlUttrykk {}

    record Og(KqlUttrykk venstre, KqlUttrykk hoeyre) implements KqlUttrykk {}

    record Eller(KqlUttrykk venstre, KqlUttrykk hoeyre) implements KqlUttrykk {}

    record Ikke(KqlUttrykk uttrykk) implements KqlUttrykk {}
}
