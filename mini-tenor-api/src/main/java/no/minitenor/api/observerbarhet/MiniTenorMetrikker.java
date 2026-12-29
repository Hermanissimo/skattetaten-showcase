package no.minitenor.api.observerbarhet;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class MiniTenorMetrikker {

    private final Counter verdikjedeFullfoert;
    private final Counter verdikjedeFeilet;

    public MiniTenorMetrikker(MeterRegistry registry) {
        this.verdikjedeFullfoert = Counter.builder("minitenor.verdikjede.fullfoert")
                .description("Antall fullfoerte verdikjedesimuleringer")
                .register(registry);
        this.verdikjedeFeilet = Counter.builder("minitenor.verdikjede.feilet")
                .description("Antall feilede verdikjedesimuleringer")
                .register(registry);
    }

    public void markerVerdikjedeFullfoert() {
        verdikjedeFullfoert.increment();
    }

    public void markerVerdikjedeFeilet() {
        verdikjedeFeilet.increment();
    }
}
