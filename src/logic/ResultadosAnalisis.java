package logic;

public class ResultadosAnalisis {
    private String lexico;
    private String sintactico;

    public ResultadosAnalisis(String lexico, String sintactico) {
        this.lexico = lexico;
        this.sintactico = sintactico;
    }

    public String getLexico() { return lexico; }
    public String getSintactico() { return sintactico; }
}