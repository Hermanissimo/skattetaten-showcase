package no.minitenor.api.feil;

public class RessursIkkeFunnetUnntak extends RuntimeException {
    public RessursIkkeFunnetUnntak(String melding) {
        super(melding);
    }
}
