package logic;

import java.util.ArrayList;

public class Analizador_lexico3 {

    // Tokens terminales según la gramática
    enum Tipos {
       ID("[a-zA-Z_][a-zA-Z0-9_]*"),
        NUM("^[0-9]+(\\.[0-9]+)?$"),  // Enteros y flotantes
        INT("\\bint\\b"),
        FLOAT("\\bfloat\\b"),
        CHAR("\\bchar\\b"),
        COMA(","),
        PUNTO_COMA(";"),
        MAS("\\+"),
        MENOS("-"),
        POR("\\*"),
        DIV("/"),
        PAR_ABRE("\\("),
        PAR_CIERRA("\\)"),
        IGUAL("="),
        DOLAR("\\$");

        public final String patron;
        Tipos(String s) {
            this.patron = s;
        }
    }

 public static ArrayList<Token> lex(String entrada) {
    ArrayList<Token> tokens = new ArrayList<>();
    int i = 0;
    StringBuilder current = new StringBuilder();

    while (i < entrada.length()) {
        char c = entrada.charAt(i);

        // Ignorar espacios
        if (Character.isWhitespace(c)) {
            if (current.length() > 0) {
                procesarToken(tokens, current.toString().trim());
                current.setLength(0);
            }
            i++;
            continue;
        }

        String simbolo = String.valueOf(c);
        if (esSimbolo(simbolo)) {
            if (current.length() > 0) {
                procesarToken(tokens, current.toString().trim());
                current.setLength(0);
            }
            procesarToken(tokens, simbolo);
            i++;
        } else {
            current.append(c);
            i++;
        }
    }

    if (current.length() > 0) {
        procesarToken(tokens, current.toString().trim());
    }

    // QUITAR ESTO COMPLETAMENTE:
    // tokens.add(new Token("$", "$"));

    return tokens; // ← Solo devuelve los tokens de la línea
}

 private static void procesarToken(ArrayList<Token> tokens, String palabra) {
    if (palabra.isEmpty()) return;

    Tipos tipo = getTokenType(palabra);

    if (tipo == null) {
        tokens.add(new Token("error", palabra));
        return;
    }

    switch (tipo) {
        case ID -> tokens.add(new Token("id", palabra));
        case NUM -> tokens.add(new Token("num", palabra));
        case INT -> tokens.add(new Token("int", palabra));
        case FLOAT -> tokens.add(new Token("float", palabra));
        case CHAR -> tokens.add(new Token("char", palabra));
        case COMA -> tokens.add(new Token(",", ","));
        case PUNTO_COMA -> tokens.add(new Token(";", ";"));
        case MAS -> tokens.add(new Token("+", "+"));
        case MENOS -> tokens.add(new Token("-", "-"));
        case POR -> tokens.add(new Token("*", "*"));
        case DIV -> tokens.add(new Token("/", "/"));
        case PAR_ABRE -> tokens.add(new Token("(", "("));
        case PAR_CIERRA -> tokens.add(new Token(")", ")"));
        case IGUAL -> tokens.add(new Token("=", "="));
        case DOLAR -> tokens.add(new Token("$", "$"));
    }
}
    

    private static boolean esSimbolo(String c) {
        return c.matches("[,+;()=\\-*/]");
    }

    private static Tipos getTokenType(String palabra) {
        // Primero intentar coincidir con palabras reservadas
        for (Tipos tipo : Tipos.values()) {
            if (tipo == Tipos.ID) continue; // Dejar ID para el final
            if (palabra.matches(tipo.patron)) {
                return tipo;
            }
        }
        // Al final, intentar ID
        if (palabra.matches(Tipos.ID.patron)) {
            return Tipos.ID;
        }
        return null;
    }
}