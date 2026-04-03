package sudoku.gui.controller;

import sudoku.model.Model;
import sudoku.gui.view.SudokuView;
import javax.swing.*;
import java.awt.event.*;

/**
 A controller that handles input and sends valid actions to Model.
 It coordinates between Model and View.
 */
public class SudokuController {
    
    private Model model;
    private SudokuView view;
    
    public SudokuController(Model model, SudokuView view) {
        this.model = model;
        this.view = view;
        
        initListeners();
        initButtonActions();
    }
    
    private void initListeners() {
        JTextField[][] cells = view.getCells();
        
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                final int row = i;
                final int col = j;
                
                cells[i][j].addKeyListener(new KeyAdapter() {
                    @Override
                    public void keyPressed(KeyEvent e) {
                        if (model.isFixed(row, col)) return;
                        
                        char keyChar = e.getKeyChar();
                        if (keyChar >= '1' && keyChar <= '9') {
                            model.setCell(row, col, Character.getNumericValue(keyChar));
                        } else if (keyChar == KeyEvent.VK_DELETE || keyChar == KeyEvent.VK_BACK_SPACE) {
                            model.clearCell(row, col);
                        }
                    }
                });
            }
        }
    }
    
    private void initButtonActions() {
        JButton[] buttons = view.getControlButtons();
        
        // Erase button
        buttons[0].addActionListener(e -> {
            int row = view.getSelectedRow();
            int col = view.getSelectedCol();
            if (row != -1 && col != -1 && !model.isFixed(row, col)) {
                model.clearCell(row, col);
            }
        });
        
        // Undo button
        buttons[1].addActionListener(e -> model.undo());
        
        // Hint button
        buttons[2].addActionListener(e -> model.giveHint());
        
        // Reset button
        buttons[3].addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(view, 
                "Reset will clear all your progress. Continue?",
                "Reset Game",
                JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                model.reset();
                view.clearSelection();
            }
        });
        
        // New Game button
        buttons[4].addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(view,
                "Start a new game? Current progress will be lost.",
                "New Game",
                JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                model.newGame();
                view.clearSelection();
            }
        });
        
        // validate button (toggle)
        buttons[5].addActionListener(e -> {
            boolean newState = !model.isValidationEnabled();
            model.setValidationEnabled(newState);
            buttons[5].setText(newState ? "Disable Validate" : "Enable Validate");
        });
        
        buttons[5].setText(model.isValidationEnabled() ? "Disable Validate" : "Enable Validate");
    }
}