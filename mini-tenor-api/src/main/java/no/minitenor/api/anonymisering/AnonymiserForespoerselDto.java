package no.minitenor.api.anonymisering;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import no.minitenor.core.anonymisering.AnonymiseringInndata;

public record AnonymiserForespoerselDto(
        @NotEmpty @Size(max = 50) List<AnonymiseringInndata> oppfoeringer) {}
