package no.minitenor.core;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import no.minitenor.core.anonymisering.AnonymiseringInndata;
import no.minitenor.core.anonymisering.AnonymiseringSammendrag;
import no.minitenor.core.anonymisering.AnonymisertResultat;
import no.minitenor.core.anonymisering.DeterministiskAnonymiserer;
import no.minitenor.core.domene.SyntetiskDatasett;
import no.minitenor.core.generator.NorskIdValidator;
import no.minitenor.core.generator.SyntetiskDataGenerator;
import no.minitenor.core.kql.KqlParser;
import no.minitenor.core.kql.KqlUttrykk;
import org.junit.jupiter.api.Test;

class KjerneFlytTest {

    @Test
    void skalGenerereAnonymisereOgParseKqlISammenhengendeKjerneflyt() {
        SyntetiskDatasett datasett = SyntetiskDataGenerator.genererDatasett(42L, 20);
        DeterministiskAnonymiserer anonymiserer =
                new DeterministiskAnonymiserer("kjerne-flyt-noekkel", "v1");

        List<AnonymiseringInndata> inndata = datasett.personer().stream()
                .map(p -> new AnonymiseringInndata(
                        p.fnr().verdi(),
                        datasett.organisasjoner().get(0).orgnr().verdi(),
                        p.fornavn(),
                        p.etternavn(),
                        p.epost(),
                        p.gateadresse()))
                .toList();

        AnonymiseringSammendrag sammendrag = anonymiserer.anonymiserListe(inndata);
        assertThat(sammendrag.oppfoeringer()).hasSize(20);
        assertThat(sammendrag.unikePersonerBevart()).isEqualTo(20);

        for (AnonymisertResultat res : sammendrag.oppfoeringer()) {
            assertThat(NorskIdValidator.erGyldigSyntetiskFoedselsnummer(res.syntetiskFnr())).isTrue();
            assertThat(NorskIdValidator.erGyldigOrganisasjonsnummer(res.syntetiskOrgnr())).isTrue();
        }

        KqlUttrykk uttrykk = KqlParser.parse(
                "sivilstand:" + datasett.personer().get(0).sivilstand().name() + " AND inntekt > 400000");
        assertThat(uttrykk).isInstanceOf(KqlUttrykk.Og.class);
    }
}
