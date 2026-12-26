package no.minitenor.core.anonymisering;

import java.util.List;

public record AnonymiseringSammendrag(
        String noekkelVersjon,
        int unikePersonerBevart,
        List<AnonymisertResultat> oppfoeringer) {}
