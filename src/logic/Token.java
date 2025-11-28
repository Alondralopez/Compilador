package logic;

public class Token {
    private String tipo;    // id, num, int, +
    private String lexema;  // A, 25, int, +

    public Token(String tipo, String lexema) {
        this.tipo = tipo;
        this.lexema = lexema;
    }

    public Token() {} // para EOF

    public String getTipo() {
        return tipo;
    }

    public String getLexema() {
        return lexema;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public void setLexema(String lexema) {
        this.lexema = lexema;
    }

    // Para la parte sintáctica
    public String getValor() {
        return tipo; // el parser solo necesita el tipo
    }

    @Override
    public String toString() {
        return tipo + "(" + lexema + ")";
    }
}
