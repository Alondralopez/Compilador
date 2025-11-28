package logic;

import java.util.LinkedHashMap;
import java.util.Map;

public class TablaSimbolos {
    private Map<String, String> simbolos;  // id -> tipo
    private StringBuilder log;

    public TablaSimbolos() {
        this.simbolos = new LinkedHashMap<>();
        this.log = new StringBuilder();
        log.append("=== TABLA DE SÍMBOLOS ===\n");
        log.append(String.format("%-15s %-10s%n", "Identificador", "Tipo"));
        log.append("----------------------------------------\n");
    }

    /**
     * Inserta un identificador con su tipo
     * @return true si se insertó, false si ya existía
     */
    public boolean insertar(String id, String tipo) {
        if (simbolos.containsKey(id)) {
            log.append(String.format("ERROR SEMÁNTICO: Redeclaración de '%s'\n", id));
            return false;
        }
        simbolos.put(id, tipo);
        log.append(String.format("%-15s %-10s%n", id, tipo));
        return true;
    }

    /**
     * Busca el tipo de un identificador
     */
    public String obtenerTipo(String id) {
        return simbolos.get(id);
    }

    /**
     * Verifica si existe
     */
    public boolean existe(String id) {
        return simbolos.containsKey(id);
    }

    /**
     * Devuelve el log para mostrar en pantalla
     */
    public String getLog() {
        if (simbolos.isEmpty()) {
            log.append("No se declararon variables.\n");
        }
        return log.toString();
    }

    /**
     * Limpia la tabla (para nuevo análisis)
     */
    public void limpiar() {
        simbolos.clear();
        log = new StringBuilder();
        log.append("=== TABLA DE SÍMBOLOS ===\n");
        log.append(String.format("%-15s %-10s%n", "Identificador", "Tipo"));
        log.append("----------------------------------------\n");
    }
}