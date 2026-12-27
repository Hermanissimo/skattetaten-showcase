package no.minitenor.api.feil;

public class DatabaseKapasitetUnntak extends RuntimeException {
    public DatabaseKapasitetUnntak(String melding) {
        super(melding);
    }
}
