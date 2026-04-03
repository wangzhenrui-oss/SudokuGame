package sudoku.model;

/**
  this represents the Sudoku board. Also maintains current values and fixed cells.
 */
public class Board {

    private int[][] grid;
    private boolean[][] fixed;

    //we initializethe  board with given puzzle
    public Board(int[][] initialGrid) {
        grid = new int[9][9];
        fixed = new boolean[9][9];

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                grid[i][j] = initialGrid[i][j];
                fixed[i][j] = initialGrid[i][j] != 0; 
            }
        }
    }

    public int getValue(int row, int col) {
        return grid[row][col];
    }

    public void setValue(int row, int col, int value) {
        grid[row][col] = value;
    }

    public boolean isFixed(int row, int col) {
        return fixed[row][col];
    }

    public void clearCell(int row, int col) {
        grid[row][col] = 0;
    }

    public int[][] getGrid() {
        return grid;
    }

    // the bellow function will reset teh board to original puzzle. 
    public void reset(int[][] initialGrid) {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                grid[i][j] = initialGrid[i][j];
            }
        }
    }
}