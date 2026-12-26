package no.minitenor.core.kql;

import java.util.ArrayList;
import java.util.List;

final class KqlLexer {

    enum TokenType {
        IDENTIFIKATOR,
        STRENG,
        KOLON,
        LIK,
        ULIK,
        STOERRE_ENN,
        STOERRE_ELLER_LIK,
        MINDRE_ENN,
        MINDRE_ELLER_LIK,
        VENSTRE_PAR,
        HOEYRE_PAR,
        AND,
        OR,
        NOT,
        SLUTT
    }

    record Token(TokenType type, String tekst, int posisjon) {}

    private KqlLexer() {
    }

    static List<Token> tokeniser(String input) {
        List<Token> tokens = new ArrayList<>();
        int i = 0;
        int n = input.length();

        while (i < n) {
            char c = input.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }
            switch (c) {
                case '(' -> {
                    tokens.add(new Token(TokenType.VENSTRE_PAR, "(", i));
                    i++;
                }
                case ')' -> {
                    tokens.add(new Token(TokenType.HOEYRE_PAR, ")", i));
                    i++;
                }
                case ':' -> {
                    tokens.add(new Token(TokenType.KOLON, ":", i));
                    i++;
                }
                case '=' -> {
                    tokens.add(new Token(TokenType.LIK, "=", i));
                    i++;
                }
                case '!' -> {
                    if (i + 1 < n && input.charAt(i + 1) == '=') {
                        tokens.add(new Token(TokenType.ULIK, "!=", i));
                        i += 2;
                    } else {
                        throw new KqlParseUnntak("Uventet tegn '!' (mente du '!=')", i);
                    }
                }
                case '>' -> {
                    if (i + 1 < n && input.charAt(i + 1) == '=') {
                        tokens.add(new Token(TokenType.STOERRE_ELLER_LIK, ">=", i));
                        i += 2;
                    } else {
                        tokens.add(new Token(TokenType.STOERRE_ENN, ">", i));
                        i++;
                    }
                }
                case '<' -> {
                    if (i + 1 < n && input.charAt(i + 1) == '=') {
                        tokens.add(new Token(TokenType.MINDRE_ELLER_LIK, "<=", i));
                        i += 2;
                    } else {
                        tokens.add(new Token(TokenType.MINDRE_ENN, "<", i));
                        i++;
                    }
                }
                case '"' -> {
                    int start = i;
                    i++;
                    StringBuilder sb = new StringBuilder();
                    while (i < n && input.charAt(i) != '"') {
                        sb.append(input.charAt(i));
                        i++;
                    }
                    if (i >= n) {
                        throw new KqlParseUnntak("Uavsluttet sitattegn", start);
                    }
                    i++;
                    tokens.add(new Token(TokenType.STRENG, sb.toString(), start));
                }
                default -> {
                    if (erOrdTegn(c)) {
                        int start = i;
                        while (i < n && erOrdTegn(input.charAt(i))) {
                            i++;
                        }
                        String ord = input.substring(start, i);
                        TokenType type = switch (ord.toUpperCase()) {
                            case "AND" -> TokenType.AND;
                            case "OR" -> TokenType.OR;
                            case "NOT" -> TokenType.NOT;
                            default -> TokenType.IDENTIFIKATOR;
                        };
                        tokens.add(new Token(type, ord, start));
                    } else {
                        throw new KqlParseUnntak("Ugyldig tegn '" + c + "'", i);
                    }
                }
            }
        }
        tokens.add(new Token(TokenType.SLUTT, "", n));
        return tokens;
    }

    private static boolean erOrdTegn(char c) {
        return Character.isLetterOrDigit(c) || c == '_' || c == '.' || c == '-';
    }
}
