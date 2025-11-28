package logic;

import java.awt.event.ActionEvent;
import javax.swing.JTextArea;
import javax.swing.event.UndoableEditEvent;
import javax.swing.event.UndoableEditListener;
import javax.swing.undo.AbstractUndoableEdit;
import javax.swing.undo.CannotRedoException;
import javax.swing.undo.CannotUndoException;
import javax.swing.undo.UndoManager;
import javax.swing.undo.UndoableEdit;

public class UndoRedo {
    private JTextArea textArea;
    private UndoManager undoManager;

    public UndoRedo(JTextArea textArea) {
        this.textArea = textArea;
        this.undoManager = new UndoManager();

        // Agregar un listener para manejar eventos de edición
        textArea.getDocument().addUndoableEditListener(new UndoableEditListener() {
            @Override
            public void undoableEditHappened(UndoableEditEvent e) {
                undoManager.addEdit(e.getEdit());
            }
        });
    }

    public void Undo(ActionEvent evt) {
        if (undoManager.canUndo()) {
            undoManager.undo();
        }
    }

    public void Redo(ActionEvent evt) {
        if (undoManager.canRedo()) {
            undoManager.redo();
        }
    }
}
