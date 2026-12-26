package no.minitenor.core.generator;

import java.time.DateTimeException;
import java.time.LocalDate;
import no.minitenor.core.domene.Kjoenn;
import no.minitenor.core.domene.SyntetiskFoedselsnummer;

public final class NorskIdValidator {

    private static final int[] FNR_K1_VEKTER = {3, 7, 6, 1, 8, 9, 4, 5, 2};
    private static final int[] FNR_K2_VEKTER = {5, 4, 3, 2, 7, 6, 5, 4, 3, 2};
    private static final int[] ORGNR_VEKTER = {3, 2, 7, 6, 5, 4, 3, 2};

    private NorskIdValidator() {
    }

    public static boolean erGyldigSyntetiskFoedselsnummer(String fnr) {
        if (fnr == null || fnr.length() != 11 || !erKunSiffer(fnr)) {
            return false;
        }
        int dag = Integer.parseInt(fnr.substring(0, 2));
        int syntetiskMaaned = Integer.parseInt(fnr.substring(2, 4));
        if (syntetiskMaaned < 81 || syntetiskMaaned > 92) {
            return false;
        }
        int ekteMaaned = syntetiskMaaned - 80;
        int toSifferAar = Integer.parseInt(fnr.substring(4, 6));
        int individnummer = Integer.parseInt(fnr.substring(6, 9));

        int aarhundre = finnAarhundre(toSifferAar, individnummer);
        if (aarhundre < 0) {
            return false;
        }
        try {
            LocalDate.of(aarhundre + toSifferAar, ekteMaaned, dag);
        } catch (DateTimeException e) {
            return false;
        }

        int k1 = beregnMod11(fnr, FNR_K1_VEKTER);
        if (k1 < 0 || k1 != Character.getNumericValue(fnr.charAt(9))) {
            return false;
        }
        int k2 = beregnMod11(fnr, FNR_K2_VEKTER);
        return k2 >= 0 && k2 == Character.getNumericValue(fnr.charAt(10));
    }

    public static boolean erGyldigOrganisasjonsnummer(String orgnr) {
        if (orgnr == null || orgnr.length() != 9 || !erKunSiffer(orgnr)) {
            return false;
        }
        char foerste = orgnr.charAt(0);
        if (foerste != '8' && foerste != '9') {
            return false;
        }
        int k = beregnMod11(orgnr, ORGNR_VEKTER);
        return k >= 0 && k == Character.getNumericValue(orgnr.charAt(8));
    }

    public static LocalDate trekkUtFoedselsdato(SyntetiskFoedselsnummer fnr) {
        String s = fnr.verdi();
        int dag = Integer.parseInt(s.substring(0, 2));
        int maaned = Integer.parseInt(s.substring(2, 4)) - 80;
        int toSifferAar = Integer.parseInt(s.substring(4, 6));
        int individnummer = Integer.parseInt(s.substring(6, 9));
        int aarhundre = finnAarhundre(toSifferAar, individnummer);
        return LocalDate.of(aarhundre + toSifferAar, maaned, dag);
    }

    public static Kjoenn trekkUtKjoenn(SyntetiskFoedselsnummer fnr) {
        int kjoennSiffer = Character.getNumericValue(fnr.verdi().charAt(8));
        return (kjoennSiffer % 2 == 0) ? Kjoenn.KVINNE : Kjoenn.MANN;
    }

    static int beregnMod11(String sifferStreng, int[] vekter) {
        int sum = 0;
        for (int i = 0; i < vekter.length; i++) {
            sum += Character.getNumericValue(sifferStreng.charAt(i)) * vekter[i];
        }
        int rest = sum % 11;
        if (rest == 0) {
            return 0;
        }
        if (rest == 1) {
            return -1;
        }
        return 11 - rest;
    }

    private static int finnAarhundre(int toSifferAar, int individnummer) {
        if (individnummer <= 499) {
            return 1900;
        }
        if (individnummer <= 749 && toSifferAar >= 54) {
            return 1800;
        }
        if (individnummer <= 999 && toSifferAar <= 39) {
            return 2000;
        }
        if (individnummer >= 900 && toSifferAar >= 40) {
            return 1900;
        }
        return -1;
    }

    private static boolean erKunSiffer(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
