package logic;

public class Analizador_Semantico {

    private final String[][] matriz = {
        {"TRUE0", "TRUE1", "FALSE"},
        {"TRUE1", "TRUE1", "FALSE"},
        {"FALSE", "FALSE", "TRUE2"}
    };

    Integer T1 = null;
    Integer T2 = null;

    private final TablaSimbolos tablaSimbolos;
    private final StringBuilder logErrores;
    private int lineaActual = 1;

    public Analizador_Semantico(TablaSimbolos tablaSimbolos, StringBuilder logErrores) {
        this.tablaSimbolos = tablaSimbolos;
        this.logErrores = logErrores;
    }

    public void setLineaActual(int linea) {
        this.lineaActual = linea;
    }

    public void pedir_id(String id) {
        String tipoStr = tablaSimbolos.obtenerTipo(id);
        if (tipoStr == null) {
            logErrores.append(String.format("Línea %d - ERROR SEMÁNTICO: Variable no declarada: '%s'\n", lineaActual, id));
            return;
        }

        int tipoNum = switch (tipoStr) {
            case "int" -> 0;
            case "float" -> 1;
            case "char" -> 2;
            default -> { yield -1; }
        };

        if (T1 == null) T1 = tipoNum;
        else if (T2 == null) T2 = tipoNum;
        else {
            logErrores.append(String.format("Línea %d - ERROR: T1 y T2 ocupados al cargar '%s'\n", lineaActual, id));
        }
    }

    // MÉTODO NUEVO PARA NÚMEROS
    public void cargarNumero(String numero) {
        int tipo = numero.contains(".") ? 1 : 0;
        if (T1 == null) T1 = tipo;
        else if (T2 == null) T2 = tipo;
        else {
            logErrores.append(String.format("Línea %d - ERROR: No hay espacio para número '%s'\n", lineaActual, numero));
        }
    }
public void reducir() {
    if (T1 == null || T2 == null) {
        logErrores.append(String.format("Línea %d - ERROR SEMÁNTICO: Faltan operandos para operación (T1=%s, T2=%s)\n",
            lineaActual, T1 != null ? tipoToString(T1) : "null", T2 != null ? tipoToString(T2) : "null"));
        return;  // ¡SOLO RETURN! NUNCA reiniciar()
    }

    String res = matriz[T1][T2];
    if (res.startsWith("TRUE")) {
        int tipoRes = Integer.parseInt(res.replace("TRUE", ""));
        T1 = tipoRes;
        T2 = null;
    } else {
        logErrores.append(String.format("Línea %d - ERROR SEMÁNTICO: Incompatibilidad de tipos: %s con %s\n",
            lineaActual, tipoToString(T1), tipoToString(T2)));
        T1 = 1;
        T2 = null;
    }
}

    public int getTipoResultado() {
        return T1 != null ? T1 : 1;
    }

  public void reiniciar() {
    T1 = null;
    T2 = null;
}

    private String tipoToString(int t) {
        return switch (t) {
            case 0 -> "int";
            case 1 -> "float";
            case 2 -> "char";
            default -> "desconocido";
        };
    }

    public Integer getT1() { return T1; }
    public Integer getT2() { return T2; }

    @Override
    public String toString() {
        return String.format("T1=%s, T2=%s", T1 != null ? tipoToString(T1) : "libre", T2 != null ? tipoToString(T2) : "libre");
    }
}