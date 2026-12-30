package no.minitenor.verdikjede.rammeverk;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class VerdikjedeKontekst {

    private final String korrelasjonsId;
    private final Map<String, Object> verdier = new HashMap<>();

    public VerdikjedeKontekst() {
        this.korrelasjonsId = "vk-" + UUID.randomUUID();
    }

    public String korrelasjonsId() {
        return korrelasjonsId;
    }

    public void sett(String noekkel, Object verdi) {
        verdier.put(noekkel, verdi);
    }

    @SuppressWarnings("unchecked")
    public <T> T hent(String noekkel, Class<T> type) {
        Object verdi = verdier.get(noekkel);
        if (verdi == null) {
            throw new IllegalStateException("Mangler verdi i verdikjede-kontekst: " + noekkel);
        }
        return (T) verdi;
    }
}
