package no.minitenor.core.generator;

import java.util.List;
import no.minitenor.core.domene.Kommune;

public final class NorskNavneKatalog {

    public static final List<String> KVINNE_FORNAVN = List.of(
            "Nora", "Emma", "Sofie", "Olivia", "Maja", "Ingrid", "Astrid", "Sigrid", "Silje", "Hanna");

    public static final List<String> MANN_FORNAVN = List.of(
            "Lukas", "Emil", "Oliver", "Jakob", "Henrik", "Olav", "Sander", "Magnus", "Eirik", "Haakon");

    public static final List<String> ETTERNAVN = List.of(
            "Hansen", "Johansen", "Olsen", "Larsen", "Andersen", "Pedersen", "Nilsen", "Kristiansen", "Solberg", "Bakken");

    public static final List<String> GATENAVN = List.of(
            "Storgata", "Kirkeveien", "Fjordveien", "Solbakken", "Skogveien", "Parkveien", "Strandgata", "Bjerkelundveien");

    public static final List<String> ORG_PREFIKS = List.of(
            "Nordisk", "Fjord", "Varde", "Kyst", "Birk", "Solvik", "Granitt", "Lyng");

    public static final List<String> ORG_SUFFIKS = List.of(
            "TestTeknologi AS", "TestKonsult AS", "TestHandel AS", "TestLogistikk AS", "TestBygg AS");

    public static final List<String> NAERINGSKODER = List.of(
            "62.010", "47.111", "41.200", "70.220", "49.410");

    public static final List<Kommune> KOMMUNER = List.of(
            Kommune.OSLO,
            Kommune.BERGEN,
            Kommune.TRONDHEIM,
            Kommune.STAVANGER,
            Kommune.TROMSOE,
            Kommune.BAERUM,
            Kommune.AALESUND,
            Kommune.KRISTIANSAND);

    private NorskNavneKatalog() {
    }
}
