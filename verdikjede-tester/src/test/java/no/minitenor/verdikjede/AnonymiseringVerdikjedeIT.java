package no.minitenor.verdikjede;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import no.minitenor.api.anonymisering.AnonymiserForespoerselDto;
import no.minitenor.core.anonymisering.AnonymiseringInndata;
import no.minitenor.core.anonymisering.AnonymiseringSammendrag;
import no.minitenor.core.generator.NorskIdValidator;
import no.minitenor.verdikjede.rammeverk.VerdikjedeKjoerer;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class AnonymiseringVerdikjedeIT extends VerdikjedeTestBase {

    @Test
    void skalAnonymisereLenkedeOppfoeringerOgValidereMod11() {
        VerdikjedeKjoerer.start("Anonymiser-og-valider referanseintegritet")
                .steg("Send lenkede PII-oppfoeringer til /api/v1/anonymiser", ctx -> {
                    AnonymiserForespoerselDto req = new AnonymiserForespoerselDto(List.of(
                            new AnonymiseringInndata("01018012345", "987654321", "Ola", "Nordmann", "ola@test.no", "Gate 1"),
                            new AnonymiseringInndata("01018012345", "987654321", "Ola", "Nordmann", "ola@test.no", "Gate 1")));
                    ResponseEntity<AnonymiseringSammendrag> resp = restTemplate.postForEntity(
                            "/api/v1/anonymiser", req, AnonymiseringSammendrag.class);
                    assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
                    ctx.sett("sammendrag", resp.getBody());
                })
                .steg("Verifiser bevart referanseintegritet og gyldig +80 Mod11", ctx -> {
                    AnonymiseringSammendrag s = ctx.hent("sammendrag", AnonymiseringSammendrag.class);
                    assertThat(s.unikePersonerBevart()).isEqualTo(1);
                    String fnr1 = s.oppfoeringer().get(0).syntetiskFnr();
                    String fnr2 = s.oppfoeringer().get(1).syntetiskFnr();
                    assertThat(fnr1).isEqualTo(fnr2);
                    assertThat(NorskIdValidator.erGyldigSyntetiskFoedselsnummer(fnr1)).isTrue();
                })
                .utfoer();
    }
}
