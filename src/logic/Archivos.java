package logic;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.JFileChooser;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;

public class Archivos {
    private File ficheroActual;
    private JTextArea textArea;

    public Archivos(JTextArea textArea) {
        this.textArea = textArea;
    }

    public void nuevoArchivo() {
        textArea.setText("");
        ficheroActual = null;
    }

    public String abrirArchivo() {
        JFileChooser fc = new JFileChooser();
        fc.setMultiSelectionEnabled(false);
        fc.setFileSelectionMode(JFileChooser.FILES_ONLY);
        
        // Agregar filtro para mostrar solo archivos .txt
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Archivos de texto (.txt)", "txt");
        fc.setFileFilter(filter);

        int seleccion = fc.showOpenDialog(null);

        if (seleccion == JFileChooser.APPROVE_OPTION) {
            ficheroActual = fc.getSelectedFile();
            try (FileReader fr = new FileReader(ficheroActual)) {
                StringBuilder contenido = new StringBuilder();
                int valor;
                while ((valor = fr.read()) != -1) {
                    contenido.append((char) valor);
                }
                textArea.setText(contenido.toString());
                return ficheroActual.getAbsolutePath(); // Devolvemos la ruta completa del archivo
            } catch (FileNotFoundException ex) {
                System.out.println("Archivo no encontrado: " + ex.getMessage());
                return null;
            } catch (IOException ex) {
                System.out.println("Error de lectura: " + ex.getMessage());
                return null;
            }
        }
        return null; // Si no se seleccionó un archivo, devolvemos null
    }

    public void guardarArchivo() {
        if (ficheroActual == null) {
            guardarComo();
        } else {
            escribirFichero();
        }
    }

    public void guardarComo() {
        JFileChooser fc = new JFileChooser();
        fc.setMultiSelectionEnabled(false);
        fc.setFileSelectionMode(JFileChooser.FILES_ONLY);
        
        // Agregar filtro para guardar solo como .txt (opcional, pero recomendado para consistencia)
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Archivos de texto (.txt)", "txt");
        fc.setFileFilter(filter);

        int seleccion = fc.showSaveDialog(null);

        if (seleccion == JFileChooser.APPROVE_OPTION) {
            ficheroActual = fc.getSelectedFile();
            // Asegurar que el archivo tenga la extensión .txt si no la tiene
            if (!ficheroActual.getName().toLowerCase().endsWith(".txt")) {
                ficheroActual = new File(ficheroActual.getAbsolutePath() + ".txt");
            }
            escribirFichero();
        }
    }

    private void escribirFichero() {
        try (FileWriter fv = new FileWriter(ficheroActual)) {
            fv.write(textArea.getText());
        } catch (IOException ex) {
            System.out.println("Error al guardar archivo: " + ex.getMessage());
        }
    }
}