package no.minitenor.core.generator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import no.minitenor.core.domene.ArbeidsforholdOppfoering;
import no.minitenor.core.domene.Kjoenn;
import no.minitenor.core.domene.Kommune;
import no.minitenor.core.domene.OrganisasjonOppfoering;
import no.minitenor.core.domene.Organisasjonsstatus;
import no.minitenor.core.domene.PersonOppfoering;
import no.minitenor.core.domene.Sivilstand;
import no.minitenor.core.domene.SyntetiskDatasett;
import no.minitenor.core.domene.SyntetiskFoedselsnummer;
import no.minitenor.core.domene.SyntetiskOrganisasjonsnummer;

public final class SyntetiskDataGenerator {

    private SyntetiskDataGenerator() {
    }

    public static SyntetiskDatasett genererDatasett(long froeverdi, int antallPersoner) {
        if (antallPersoner < 1) {
            throw new IllegalArgumentException("antallPersoner maa vaere minst 1");
        }
        Random tilfeldig = new Random(froeverdi);
        int antallOrg = Math.max(3, antallPersoner / 5);

        List<OrganisasjonOppfoering> organisasjoner = new ArrayList<>(antallOrg);
        for (int i = 0; i < antallOrg; i++) {
            SyntetiskOrganisasjonsnummer orgnr = NorskIdGenerator.genererOrganisasjonsnummer(tilfeldig);
            String navn = NorskNavneKatalog.ORG_PREFIKS.get(tilfeldig.nextInt(NorskNavneKatalog.ORG_PREFIKS.size()))
                    + " "
                    + NorskNavneKatalog.ORG_SUFFIKS.get(tilfeldig.nextInt(NorskNavneKatalog.ORG_SUFFIKS.size()));
            String naeringskode = NorskNavneKatalog.NAERINGSKODER.get(
                    tilfeldig.nextInt(NorskNavneKatalog.NAERINGSKODER.size()));
            Organisasjonsstatus status = (tilfeldig.nextInt(10) < 8)
                    ? Organisasjonsstatus.AKTIV
                    : Organisasjonsstatus.INAKTIV;
            Kommune kommune = NorskNavneKatalog.KOMMUNER.get(tilfeldig.nextInt(NorskNavneKatalog.KOMMUNER.size()));
            organisasjoner.add(new OrganisasjonOppfoering(orgnr, navn, naeringskode, status, kommune));
        }

        List<PersonOppfoering> personer = new ArrayList<>(antallPersoner);
        List<ArbeidsforholdOppfoering> arbeidsforhold = new ArrayList<>();
        Sivilstand[] sivilstander = Sivilstand.values();

        for (int i = 0; i < antallPersoner; i++) {
            Kjoenn kjoenn = tilfeldig.nextBoolean() ? Kjoenn.KVINNE : Kjoenn.MANN;
            int aar = 1955 + tilfeldig.nextInt(50);
            int dagIAaret = 1 + tilfeldig.nextInt(365);
            LocalDate foedselsdato = LocalDate.ofYearDay(aar, dagIAaret);
            SyntetiskFoedselsnummer fnr = NorskIdGenerator.genererFoedselsnummer(foedselsdato, kjoenn, tilfeldig);

            List<String> fornavnListe = (kjoenn == Kjoenn.KVINNE)
                    ? NorskNavneKatalog.KVINNE_FORNAVN
                    : NorskNavneKatalog.MANN_FORNAVN;
            String fornavn = fornavnListe.get(tilfeldig.nextInt(fornavnListe.size()));
            String etternavn = NorskNavneKatalog.ETTERNAVN.get(tilfeldig.nextInt(NorskNavneKatalog.ETTERNAVN.size()));
            Sivilstand sivilstand = sivilstander[tilfeldig.nextInt(sivilstander.length)];
            Kommune kommune = NorskNavneKatalog.KOMMUNER.get(tilfeldig.nextInt(NorskNavneKatalog.KOMMUNER.size()));
            String gateadresse = NorskNavneKatalog.GATENAVN.get(tilfeldig.nextInt(NorskNavneKatalog.GATENAVN.size()))
                    + " " + (1 + tilfeldig.nextInt(120));
            String epost = (fornavn + "." + etternavn + "." + i + "@syntetisk-eksempel.no").toLowerCase();

            personer.add(new PersonOppfoering(
                    fnr, fornavn, etternavn, foedselsdato, kjoenn, sivilstand, kommune, gateadresse, epost));

            if (tilfeldig.nextInt(10) < 8) {
                OrganisasjonOppfoering arbeidsgiver = organisasjoner.get(tilfeldig.nextInt(organisasjoner.size()));
                int inntekt = 380_000 + tilfeldig.nextInt(650_000);
                LocalDate startdato = LocalDate.of(2015 + tilfeldig.nextInt(10), 1 + tilfeldig.nextInt(12), 1);
                arbeidsforhold.add(new ArbeidsforholdOppfoering(
                        fnr, arbeidsgiver.orgnr(), inntekt, startdato, true));
            }
        }

        return new SyntetiskDatasett(
                froeverdi,
                List.copyOf(personer),
                List.copyOf(organisasjoner),
                List.copyOf(arbeidsforhold));
    }
}
