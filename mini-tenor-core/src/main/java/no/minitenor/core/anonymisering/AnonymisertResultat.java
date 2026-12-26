package no.minitenor.core.anonymisering;

public record AnonymisertResultat(
        String syntetiskFnr,
        String syntetiskOrgnr,
        String syntetiskFornavn,
        String syntetiskEtternavn,
        String syntetiskEpost,
        String syntetiskGateadresse) {}
