package no.minitenor.core.kql;

public class KqlParseUnntak extends RuntimeException {

    private final int posisjon;

    public KqlParseUnntak(String melding, int posisjon) {
        super(melding + " (posisjon " + posisjon + ")");
        this.posisjon = posisjon;
    }

    public int posisjon() {
        return posisjon;
    }
}
