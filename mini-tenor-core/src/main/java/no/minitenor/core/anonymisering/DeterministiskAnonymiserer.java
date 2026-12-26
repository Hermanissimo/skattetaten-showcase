package no.minitenor.core.anonymisering;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import no.minitenor.core.domene.Kjoenn;
import no.minitenor.core.generator.NorskIdGenerator;
import no.minitenor.core.generator.NorskNavneKatalog;

public final class DeterministiskAnonymiserer {

    private static final String HMAC_ALGORITME = "HmacSHA256";

    private final byte[] noekkelBytes;
    private final String noekkelVersjon;

    public DeterministiskAnonymiserer(String hemmeligNoekkel, String noekkelVersjon) {
        if (hemmeligNoekkel == null || hemmeligNoekkel.isBlank()) {
            throw new IllegalArgumentException("hemmeligNoekkel kan ikke vaere tom");
        }
        if (noekkelVersjon == null || noekkelVersjon.isBlank()) {
            throw new IllegalArgumentException("noekkelVersjon kan ikke vaere tom");
        }
        this.noekkelBytes = hemmeligNoekkel.getBytes(StandardCharsets.UTF_8);
        this.noekkelVersjon = noekkelVersjon;
    }

    public AnonymiseringSammendrag anonymiserListe(List<AnonymiseringInndata> oppfoeringer) {
        if (oppfoeringer == null) {
            return new AnonymiseringSammendrag(noekkelVersjon, 0, List.of());
        }
        Set<String> unikeSyntetiskeFnr = new HashSet<>();
        List<AnonymisertResultat> resultater = oppfoeringer.stream()
                .map(inn -> {
                    AnonymisertResultat ut = anonymiserEnkelt(inn);
                    if (ut.syntetiskFnr() != null) {
                        unikeSyntetiskeFnr.add(ut.syntetiskFnr());
                    }
                    return ut;
                })
                .toList();

        return new AnonymiseringSammendrag(noekkelVersjon, unikeSyntetiskeFnr.size(), resultater);
    }

    private AnonymisertResultat anonymiserEnkelt(AnonymiseringInndata inn) {
        long personFroe = beregnHmacFroe("fnr", inn.fnr());
        Random personTilfeldig = new Random(personFroe);

        Kjoenn kjoenn = personTilfeldig.nextBoolean() ? Kjoenn.KVINNE : Kjoenn.MANN;
        int aar = 1955 + personTilfeldig.nextInt(50);
        int dagIAaret = 1 + personTilfeldig.nextInt(365);
        LocalDate foedselsdato = LocalDate.ofYearDay(aar, dagIAaret);
        String syntetiskFnr = NorskIdGenerator.genererFoedselsnummer(foedselsdato, kjoenn, personTilfeldig).verdi();

        List<String> fornavnListe = (kjoenn == Kjoenn.KVINNE)
                ? NorskNavneKatalog.KVINNE_FORNAVN
                : NorskNavneKatalog.MANN_FORNAVN;
        String syntetiskFornavn = fornavnListe.get(personTilfeldig.nextInt(fornavnListe.size()));
        String syntetiskEtternavn = NorskNavneKatalog.ETTERNAVN.get(
                personTilfeldig.nextInt(NorskNavneKatalog.ETTERNAVN.size()));

        String syntetiskOrgnr = null;
        if (inn.orgnr() != null && !inn.orgnr().isBlank()) {
            long orgFroe = beregnHmacFroe("orgnr", inn.orgnr());
            syntetiskOrgnr = NorskIdGenerator.genererOrganisasjonsnummer(new Random(orgFroe)).verdi();
        }

        String syntetiskEpost = (syntetiskFornavn + "." + syntetiskEtternavn + "."
                + Math.abs(personFroe % 10_000) + "@syntetisk-eksempel.no").toLowerCase();

        long adresseFroe = beregnHmacFroe("adresse", inn.gateadresse());
        Random adresseTilfeldig = new Random(adresseFroe);
        String syntetiskGateadresse = NorskNavneKatalog.GATENAVN.get(
                adresseTilfeldig.nextInt(NorskNavneKatalog.GATENAVN.size()))
                + " " + (1 + adresseTilfeldig.nextInt(120));

        return new AnonymisertResultat(
                syntetiskFnr,
                syntetiskOrgnr,
                syntetiskFornavn,
                syntetiskEtternavn,
                syntetiskEpost,
                syntetiskGateadresse);
    }

    private long beregnHmacFroe(String domene, String verdi) {
        String normalisert = (verdi == null || verdi.isBlank()) ? "<TOM>" : verdi.trim();
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITME);
            mac.init(new SecretKeySpec(noekkelBytes, HMAC_ALGORITME));
            byte[] hash = mac.doFinal((noekkelVersjon + ":" + domene + ":" + normalisert)
                    .getBytes(StandardCharsets.UTF_8));
            return ByteBuffer.wrap(hash).getLong();
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("Klarte ikke aa beregne HMAC-SHA256", e);
        }
    }
}
