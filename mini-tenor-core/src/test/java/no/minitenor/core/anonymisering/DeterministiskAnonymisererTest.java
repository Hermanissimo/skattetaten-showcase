package no.minitenor.core.anonymisering;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import no.minitenor.core.generator.NorskIdValidator;
import org.junit.jupiter.api.Test;

class DeterministiskAnonymisererTest {

    @Test
    void skalBevareReferanseintegritetForSammePersonPaaTversAvOppfoeringer() {
        DeterministiskAnonymiserer anonymiserer =
                new DeterministiskAnonymiserer("hemmelig-testnoekkel-32-tegn-123", "v1");

        AnonymiseringInndata rad1 = new AnonymiseringInndata(
                "01018012345", "987654321", "Ola", "Nordmann", "ola@eksempel.no", "Storgata 1");
        AnonymiseringInndata rad2 = new AnonymiseringInndata(
                "01018012345", "987654321", "Ola", "Nordmann", "ola@eksempel.no", "Storgata 1");
        AnonymiseringInndata rad3 = new AnonymiseringInndata(
                "02029054321", "987654321", "Kari", "Hansen", "kari@eksempel.no", "Parkveien 9");

        AnonymiseringSammendrag sammendrag = anonymiserer.anonymiserListe(List.of(rad1, rad2, rad3));

        assertThat(sammendrag.oppfoeringer()).hasSize(3);
        assertThat(sammendrag.unikePersonerBevart()).isEqualTo(2);
        assertThat(sammendrag.noekkelVersjon()).isEqualTo("v1");

        AnonymisertResultat r1 = sammendrag.oppfoeringer().get(0);
        AnonymisertResultat r2 = sammendrag.oppfoeringer().get(1);
        AnonymisertResultat r3 = sammendrag.oppfoeringer().get(2);

        assertThat(r1.syntetiskFnr()).isEqualTo(r2.syntetiskFnr());
        assertThat(r1.syntetiskFornavn()).isEqualTo(r2.syntetiskFornavn());
        assertThat(r1.syntetiskFnr()).isNotEqualTo(r3.syntetiskFnr());
        assertThat(r1.syntetiskOrgnr()).isEqualTo(r3.syntetiskOrgnr());
    }

    @Test
    void skalGiGyldigeSyntetiskeMod11IderOgAldriLekkeOriginalPii() {
        DeterministiskAnonymiserer anonymiserer =
                new DeterministiskAnonymiserer("hemmelig-testnoekkel-32-tegn-123", "v1");

        AnonymiseringInndata inn = new AnonymiseringInndata(
                "11223344556", "912345678", "HemmeligFornavn", "HemmeligEtternavn",
                "hemmelig@privat.no", "HemmeligGate 99");

        AnonymisertResultat ut = anonymiserer.anonymiserListe(List.of(inn)).oppfoeringer().get(0);

        assertThat(NorskIdValidator.erGyldigSyntetiskFoedselsnummer(ut.syntetiskFnr())).isTrue();
        assertThat(NorskIdValidator.erGyldigOrganisasjonsnummer(ut.syntetiskOrgnr())).isTrue();
        assertThat(ut.syntetiskFornavn()).doesNotContain("Hemmelig");
        assertThat(ut.syntetiskEtternavn()).doesNotContain("Hemmelig");
        assertThat(ut.syntetiskEpost()).doesNotContain("hemmelig@privat.no");
        assertThat(ut.syntetiskGateadresse()).doesNotContain("HemmeligGate");
    }

    @Test
    void skalHaandtereNullOgTommeValgfrieFelterUtenFeil() {
        DeterministiskAnonymiserer anonymiserer =
                new DeterministiskAnonymiserer("hemmelig-testnoekkel-32-tegn-123", "v1");

        AnonymiseringInndata inn = new AnonymiseringInndata(
                "01018012345", null, null, "", null, "  ");

        AnonymisertResultat ut = anonymiserer.anonymiserListe(List.of(inn)).oppfoeringer().get(0);

        assertThat(NorskIdValidator.erGyldigSyntetiskFoedselsnummer(ut.syntetiskFnr())).isTrue();
        assertThat(ut.syntetiskOrgnr()).isNull();
        assertThat(ut.syntetiskFornavn()).isNotBlank();
    }

    @Test
    void skalEndreUtdataVedNoekkelrotasjon() {
        DeterministiskAnonymiserer v1 = new DeterministiskAnonymiserer("noekkel-versjon-1", "v1");
        DeterministiskAnonymiserer v2 = new DeterministiskAnonymiserer("noekkel-versjon-2", "v2");

        AnonymiseringInndata inn = new AnonymiseringInndata(
                "01018012345", "987654321", "Ola", "Nordmann", "ola@eksempel.no", "Storgata 1");

        String fnrV1 = v1.anonymiserListe(List.of(inn)).oppfoeringer().get(0).syntetiskFnr();
        String fnrV2 = v2.anonymiserListe(List.of(inn)).oppfoeringer().get(0).syntetiskFnr();

        assertThat(fnrV1).isNotEqualTo(fnrV2);
    }
}
