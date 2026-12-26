package no.minitenor.core.kql;

import java.util.List;
import no.minitenor.core.kql.KqlLexer.Token;
import no.minitenor.core.kql.KqlLexer.TokenType;

public final class KqlParser {

    private static final int MAKS_LENGDE = 500;
    private static final int MAKS_DYBDE = 10;

    private final List<Token> tokens;
    private int pos = 0;
    private int dybde = 0;

    private KqlParser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public static KqlUttrykk parse(String spoerring) {
        if (spoerring == null || spoerring.isBlank()) {
            throw new KqlParseUnntak("KQL-spoerring kan ikke vaere tom", 0);
        }
        if (spoerring.length() > MAKS_LENGDE) {
            throw new KqlParseUnntak("KQL-spoerring overskrider maks lengde paa " + MAKS_LENGDE, MAKS_LENGDE);
        }
        List<Token> tokens = KqlLexer.tokeniser(spoerring);
        KqlParser parser = new KqlParser(tokens);
        KqlUttrykk resultat = parser.parseEller();
        if (parser.gjeldende().type() != TokenType.SLUTT) {
            throw new KqlParseUnntak(
                    "Uventet symbol '" + parser.gjeldende().tekst() + "'",
                    parser.gjeldende().posisjon());
        }
        return resultat;
    }

    private KqlUttrykk parseEller() {
        KqlUttrykk venstre = parseOg();
        while (gjeldende().type() == TokenType.OR) {
            neste();
            KqlUttrykk hoeyre = parseOg();
            venstre = new KqlUttrykk.Eller(venstre, hoeyre);
        }
        return venstre;
    }

    private KqlUttrykk parseOg() {
        KqlUttrykk venstre = parseIkke();
        while (gjeldende().type() == TokenType.AND) {
            neste();
            KqlUttrykk hoeyre = parseIkke();
            venstre = new KqlUttrykk.Og(venstre, hoeyre);
        }
        return venstre;
    }

    private KqlUttrykk parseIkke() {
        if (gjeldende().type() == TokenType.NOT) {
            neste();
            return new KqlUttrykk.Ikke(parseIkke());
        }
        return parsePrimaer();
    }

    private KqlUttrykk parsePrimaer() {
        Token t = gjeldende();
        if (t.type() == TokenType.VENSTRE_PAR) {
            dybde++;
            if (dybde > MAKS_DYBDE) {
                throw new KqlParseUnntak("For dyp parentesnesting (maks " + MAKS_DYBDE + ")", t.posisjon());
            }
            neste();
            KqlUttrykk indre = parseEller();
            if (gjeldende().type() != TokenType.HOEYRE_PAR) {
                throw new KqlParseUnntak("Mangler avsluttende ')'", gjeldende().posisjon());
            }
            neste();
            dybde--;
            return indre;
        }
        if (t.type() != TokenType.IDENTIFIKATOR) {
            throw new KqlParseUnntak("Forventet feltnavn eller '('", t.posisjon());
        }
        Token feltToken = neste();
        KqlFelt felt = KqlFelt.fraNavn(feltToken.tekst(), feltToken.posisjon());

        Token opToken = neste();
        KqlOperator operator = switch (opToken.type()) {
            case KOLON, LIK -> KqlOperator.LIK;
            case ULIK -> KqlOperator.ULIK;
            case STOERRE_ENN -> KqlOperator.STOERRE_ENN;
            case STOERRE_ELLER_LIK -> KqlOperator.STOERRE_ELLER_LIK;
            case MINDRE_ENN -> KqlOperator.MINDRE_ENN;
            case MINDRE_ELLER_LIK -> KqlOperator.MINDRE_ELLER_LIK;
            default -> throw new KqlParseUnntak(
                    "Forventet operator (:, =, !=, >, >=, <, <=) etter '" + feltToken.tekst() + "'",
                    opToken.posisjon());
        };

        Token verdiToken = gjeldende();
        if (verdiToken.type() != TokenType.IDENTIFIKATOR && verdiToken.type() != TokenType.STRENG) {
            throw new KqlParseUnntak("Forventet verdi etter operator", verdiToken.posisjon());
        }
        neste();
        felt.validerVerdi(verdiToken.tekst(), operator, verdiToken.posisjon());
        return new KqlUttrykk.Sammenligning(felt, operator, verdiToken.tekst());
    }

    private Token gjeldende() {
        return tokens.get(pos);
    }

    private Token neste() {
        Token t = tokens.get(pos);
        if (pos < tokens.size() - 1) {
            pos++;
        }
        return t;
    }
}
