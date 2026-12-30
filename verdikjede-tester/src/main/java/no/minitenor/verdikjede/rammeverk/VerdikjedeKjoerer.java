package no.minitenor.verdikjede.rammeverk;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class VerdikjedeKjoerer {

    private record PlanlagtSteg(String navn, Consumer<VerdikjedeKontekst> handling) {}

    private final String scenarioNavn;
    private final VerdikjedeKontekst kontekst = new VerdikjedeKontekst();
    private final List<PlanlagtSteg> steg = new ArrayList<>();

    private VerdikjedeKjoerer(String scenarioNavn) {
        this.scenarioNavn = scenarioNavn;
    }

    public static VerdikjedeKjoerer start(String scenarioNavn) {
        return new VerdikjedeKjoerer(scenarioNavn);
    }

    public VerdikjedeKjoerer steg(String navn, Consumer<VerdikjedeKontekst> handling) {
        steg.add(new PlanlagtSteg(navn, handling));
        return this;
    }

    public List<VerdikjedeStegResultat> utfoer() {
        List<VerdikjedeStegResultat> resultater = new ArrayList<>();
        for (PlanlagtSteg s : steg) {
            long start = System.currentTimeMillis();
            try {
                s.handling().accept(kontekst);
                resultater.add(new VerdikjedeStegResultat(s.navn(), true, System.currentTimeMillis() - start, null));
            } catch (Throwable t) {
                resultater.add(new VerdikjedeStegResultat(
                        s.navn(), false, System.currentTimeMillis() - start, t.getMessage()));
                throw new AssertionError(formaterFeilrapport(resultater), t);
            }
        }
        return resultater;
    }

    private String formaterFeilrapport(List<VerdikjedeStegResultat> resultater) {
        StringBuilder sb = new StringBuilder();
        sb.append("Verdikjede-scenario feilet: ").append(scenarioNavn)
                .append(" (korrelasjonsId=").append(kontekst.korrelasjonsId()).append(")\n");
        for (VerdikjedeStegResultat r : resultater) {
            sb.append(String.format("  [%s] %s (%d ms)%s%n",
                    r.vellykket() ? "OK" : "FEIL",
                    r.stegNavn(),
                    r.varighetMs(),
                    r.feilmelding() != null ? " -> " + r.feilmelding() : ""));
        }
        return sb.toString();
    }
}
