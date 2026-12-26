package no.minitenor.core.anonymisering;

public record AnonymiseringInndata(
        String fnr,
        String orgnr,
        String fornavn,
        String etternavn,
        String epost,
        String gateadresse) {}
