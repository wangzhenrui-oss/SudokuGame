package sudoku.model;

// It represents a single user move. Also used for undo functionality.

public class Move {
    public int row;
    public int col;
    public int previousValue;

    public Move(int row, int col, int previousValue) {
        this.row = row;
        this.col = col;
        this.previousValue = previousValue;
    }
}