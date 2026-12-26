package no.minitenor.core.generator;

import java.time.LocalDate;
import java.util.Random;
import no.minitenor.core.domene.Kjoenn;
import no.minitenor.core.domene.SyntetiskFoedselsnummer;
import no.minitenor.core.domene.SyntetiskOrganisasjonsnummer;

public final class NorskIdGenerator {

    private static final int[] FNR_K1_VEKTER = {3, 7, 6, 1, 8, 9, 4, 5, 2};
    private static final int[] FNR_K2_VEKTER = {5, 4, 3, 2, 7, 6, 5, 4, 3, 2};
    private static final int[] ORGNR_VEKTER = {3, 2, 7, 6, 5, 4, 3, 2};

    private NorskIdGenerator() {
    }

    public static SyntetiskFoedselsnummer genererFoedselsnummer(
            LocalDate foedselsdato, Kjoenn kjoenn, Random tilfeldig) {
        int aar = foedselsdato.getYear();
        int minIndivid;
        int maksIndivid;
        if (aar >= 1900 && aar <= 1999) {
            minIndivid = 0;
            maksIndivid = 499;
        } else if (aar >= 2000 && aar <= 2039) {
            minIndivid = 500;
            maksIndivid = 999;
        } else {
            throw new IllegalArgumentException("Stoetter kun foedselsaar mellom 1900 og 2039: " + aar);
        }

        String datoDel = String.format(
                "%02d%02d%02d",
                foedselsdato.getDayOfMonth(),
                foedselsdato.getMonthValue() + 80,
                aar % 100);

        int startIndivid = minIndivid + tilfeldig.nextInt(maksIndivid - minIndivid + 1);
        int intervallStorrelse = maksIndivid - minIndivid + 1;

        for (int offset = 0; offset < intervallStorrelse; offset++) {
            int individ = minIndivid + ((startIndivid - minIndivid + offset) % intervallStorrelse);
            boolean erPartall = (individ % 2 == 0);
            if ((kjoenn == Kjoenn.KVINNE && !erPartall) || (kjoenn == Kjoenn.MANN && erPartall)) {
                continue;
            }
            String niSiffer = datoDel + String.format("%03d", individ);
            int k1 = NorskIdValidator.beregnMod11(niSiffer, FNR_K1_VEKTER);
            if (k1 < 0) {
                continue;
            }
            String tiSiffer = niSiffer + k1;
            int k2 = NorskIdValidator.beregnMod11(tiSiffer, FNR_K2_VEKTER);
            if (k2 < 0) {
                continue;
            }
            return new SyntetiskFoedselsnummer(tiSiffer + k2);
        }
        throw new IllegalStateException("Klarte ikke aa generere gyldig syntetisk foedselsnummer for " + foedselsdato);
    }

    public static SyntetiskOrganisasjonsnummer genererOrganisasjonsnummer(Random tilfeldig) {
        while (true) {
            int foerste = tilfeldig.nextBoolean() ? 8 : 9;
            int resten = tilfeldig.nextInt(10_000_000);
            String aatteSiffer = String.format("%d%07d", foerste, resten);
            int k = NorskIdValidator.beregnMod11(aatteSiffer, ORGNR_VEKTER);
            if (k >= 0) {
                return new SyntetiskOrganisasjonsnummer(aatteSiffer + k);
            }
        }
    }
}
