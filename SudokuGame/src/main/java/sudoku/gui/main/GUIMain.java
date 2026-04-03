package sudoku.gui.main;

import sudoku.model.Model;
import sudoku.gui.view.SudokuView;
import sudoku.gui.controller.SudokuController;

public class GUIMain {
    public static void main(String[] args) {
        Model model = new Model();
        SudokuView view = new SudokuView(model);
        new SudokuController(model, view);
    }
}