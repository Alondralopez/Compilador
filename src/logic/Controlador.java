package logic;

import java.io.*;
import java.util.ArrayList;
import java.util.Stack;
import javax.swing.JTextArea;

public class Controlador {
    private JTextArea textArea;
    private StringBuilder resultadoSintactico;
    private TablaSimbolos tablaSimbolos;
    private StringBuilder resultadoSemantico;

    public Controlador(JTextArea textArea) {
        this.textArea = textArea;
        this.resultadoSintactico = new StringBuilder();
        this.resultadoSemantico = new StringBuilder();
        this.tablaSimbolos = new TablaSimbolos();
    }

    public synchronized ResultadosAnalisis Analizar() throws IOException {
        tablaSimbolos.limpiar();
        resultadoSemantico.setLength(0);
        resultadoSemantico.append("=== ANÁLISIS SEMÁNTICO ===\n");

        int numlinea = 0;
        File archivo = new File("archivo.txt");
        try (PrintWriter escribir = new PrintWriter(archivo)) {
            escribir.print(textArea.getText());
        }

        StringBuilder resultadoLexico = new StringBuilder();
        ArrayList<Token> todosTokens = new ArrayList<>();
        resultadoLexico.append("Análisis léxico:\n");
        String tipoActual = null;

        // ==================== ANÁLISIS LÉXICO + TABLA DE SÍMBOLOS ====================
        try (BufferedReader reader = new BufferedReader(new FileReader("archivo.txt"))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                numlinea++;
                
                ArrayList<Token> tokens = Analizador_lexico3.lex(linea);

                StringBuilder lineaTokens = new StringBuilder();
                boolean linea_error = false;
                StringBuilder lineaErrores = new StringBuilder();

                for (Token token : tokens) {
                    String valor = token.getValor();
                    if (valor.startsWith("Error: ")) {
                        if (!linea_error) {
                            lineaErrores.append("Error en la línea ").append(numlinea).append(": ");
                            linea_error = true;
                        } else lineaErrores.append(", ");
                        lineaErrores.append(valor.substring(7));
                    } else {
                        if (lineaTokens.length() > 0) lineaTokens.append(" ");
                        lineaTokens.append(valor);
                        todosTokens.add(token);
                    }
                }
                if (linea_error) resultadoLexico.append(lineaErrores).append("\n");
                if (lineaTokens.length() > 0) resultadoLexico.append(lineaTokens).append("\n");

              // ==================== CONSTRUCCIÓN DE TABLA DE SÍMBOLOS ====================
for (Token t : tokens) {
    String tipoToken = t.getTipo();
    String lexema = t.getLexema();

    if (tipoToken.matches("int|float|char")) {
        tipoActual = tipoToken;  // Ej: "int", "float", "char"
        System.out.println("Tipo detectado: " + tipoActual);
    }
    else if (tipoToken.equals("id") && tipoActual != null) {
        boolean insertado = tablaSimbolos.insertar(lexema, tipoActual);
        System.out.println("Insertando: " + lexema + " como " + tipoActual + " → " + (insertado ? "OK" : "REDECLARADO"));
    }
    else if (tipoToken.equals(",") || tipoToken.equals(";")) {
        // La coma NO resetea el tipo → permite: int a, b, c;
        if (tipoToken.equals(";")) {
            tipoActual = null;  // Solo el ; termina la declaración
            System.out.println("Fin de declaración (;)");
        }
        // Si es coma, tipoActual sigue activo
    }
}
            }
        }
        
        // ==================== ANÁLISIS SINTÁCTICO ====================
        String[] arregloTokens = new String[todosTokens.size() + 1];
        for (int i = 0; i < todosTokens.size(); i++) {
            arregloTokens[i] = todosTokens.get(i).getValor();
        }
        arregloTokens[arregloTokens.length - 1] = "$";

        Analizador_Sintactico analizador = new Analizador_Sintactico();
        analizador.analisis(arregloTokens);
   // Remueve la fila redundante donde antes hacías:
// resultadoSemantico.setLength(0);
// resultadoSemantico.append("=== ANÁLISIS SEMÁNTICO ===\n");
// (ya la vuelves a añadir más abajo)

/* ------------------ BUCLE SEMÁNTICO CORREGIDO ------------------ */
Analizador_Semantico as = new Analizador_Semantico(tablaSimbolos, resultadoSemantico);
Stack<String> pilaOperadores = new Stack<>();
int lineaActual = 1;
String idIzquierda = null;  // Para =
int tipoIzquierda = -1;

for (Token token : todosTokens) {
    String tipo = token.getTipo();
    String lexema = token.getLexema();

    // Establecer la línea en el analizador inmediatamente (antes de cualquier acción)
    as.setLineaActual(lineaActual);

    // Mostrar token con la línea actual (no incrementamos aquí)
    System.out.println("\n--- Token: " + token + " | Línea: " + lineaActual);

    // GUARDAR LADO IZQUIERDO DE =
    if (tipo.equals("=")) {
        // Si antes del '=' había un identificador cargado en T1 -> es la variable izquierda
        if (as.getT1() != null && as.getT2() == null) {
            tipoIzquierda = as.getT1();
        } else {
            // Si no está en T1, intentar obtener el tipo desde la tabla (por si el id fue reiniciado)
            // (opcional) podemos intentar rescatar el id si guardaste su lexema
        }
        as.reiniciar();
        continue;
    }

    // IDENTIFICADORES
    if (tipo.equals("id")) {
        // Si ya hay dos operandos y hay operadores en la pila, reducir antes de aceptar nuevo id
        if (as.getT1() != null && as.getT2() != null && !pilaOperadores.isEmpty()) {
            pilaOperadores.pop();
            as.reducir();
            as.reiniciar();
        }
        as.pedir_id(lexema);
    }

    // NÚMEROS
    else if (tipo.equals("num")) {
        if (as.getT1() != null && as.getT2() != null && !pilaOperadores.isEmpty()) {
            pilaOperadores.pop();
            as.reducir();
            as.reiniciar();
        }
        as.cargarNumero(lexema);
    }

    // OPERADORES (incluye paréntesis)
    else if (tipo.equals("+") || tipo.equals("-") || tipo.equals("*") || tipo.equals("/") || tipo.equals("(")) {
        String op = lexema;

        if (op.equals("(")) {
            pilaOperadores.push(op);
            continue;
        }

        while (!pilaOperadores.isEmpty()) {
            String tope = pilaOperadores.peek();
            if (tope.equals("(")) break;

            int p1 = precedencia(op);
            int p2 = precedencia(tope);
            if (p2 >= p1) {
                pilaOperadores.pop();
                as.reducir();
                as.reiniciar();
            } else break;
        }
        pilaOperadores.push(op);
    }

    // FIN DE EXPRESIÓN (procesar al encontrar ';' o al final '$')
    else if (tipo.equals(";") || tipo.equals("$")) {
        // procesar todas las reducciones pendientes
        while (!pilaOperadores.isEmpty()) {
            String op = pilaOperadores.pop();
            if (op.equals("(")) {
                resultadoSemantico.append("Línea " + lineaActual + " - ERROR: Paréntesis sin cerrar\n");
                break;
            }
            as.reducir();
            as.reiniciar();
        }

        // Si quedó un resultado en T1, comprobar asignación (si hubo '=' antes)
        if (as.getT1() != null) {
            int tipoDerecha = as.getTipoResultado();

            if (tipoIzquierda != -1 && tipoIzquierda != tipoDerecha) {
                resultadoSemantico.append(String.format(
                    "Línea %d - ERROR SEMÁNTICO: Asignación inválida: %s = %s\n",
                    lineaActual, tipoToString(tipoIzquierda), tipoToString(tipoDerecha)
                ));
            } else if (tipoIzquierda != -1) {
                resultadoSemantico.append(String.format(
                    "Línea %d - Asignación correcta: %s = %s\n",
                    lineaActual, tipoToString(tipoIzquierda), tipoToString(tipoDerecha)
                ));
            } else {
                resultadoSemantico.append(String.format(
                    "Línea %d - Expresión válida → tipo: %s\n",
                    lineaActual, tipoToString(tipoDerecha)
                ));
            }

            tipoIzquierda = -1;
            as.reiniciar();
        }

        // aquí SÍ incrementamos la línea: el ';' ya terminó la línea actual
        if (tipo.equals(";")) lineaActual++;
    }
}

// Al terminar todo:
resultadoSemantico.append("Análisis semántico completado.\n");


        // ==================== RETORNO FINAL ====================
        return new ResultadosAnalisis(
            resultadoLexico.toString(),
            resultadoSintactico.toString() + "\n" +
            tablaSimbolos.getLog() + "\n" +
            resultadoSemantico.toString()
        );
    }
// MÉTODO AUXILIAR (agrega esto en la clase Controlador)
private int precedencia(String op) {
    return switch (op) {
        case "+", "-" -> 1;
        case "*", "/" -> 2;
        default -> 0;
    };
}

private String tipoToString(int t) {
    return switch (t) {
        case 0 -> "int";
        case 1 -> "float";
        case 2 -> "char";
        default -> "desconocido";
    };
}

}