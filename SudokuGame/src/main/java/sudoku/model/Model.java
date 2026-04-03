package sudoku.model;

import java.util.*;

/**
  This is the core game logic for SudokuGame i am developing 
  It implements rules, undo, hint, and puzzle management.
  Observable for MVC pattern.
 
 * Class Invariants:
  - grid is always 9x9
  - values are always 0-9 (0 represents empty)
  - fixed cells never change after initialization
  - history stack only contains moves on non-fixed cells
 */
public class Model extends Observable {

    private Board board;
    private int[][] initialGrid;
    private Stack<Move> history;
    
    // these are flags for game features
    private boolean validationEnabled = true;
    private boolean hintEnabled = true;
    private boolean randomPuzzle = true;
    
    private PuzzleLoader loader;
    private List<int[]> invalidCells; 
    
    /*
      A constructor loads the initial puzzle.
      Pre-condition, puzzles.txt must exist in resources folder
      Post-condition, the board is initialized with a valid puzzle
     */
    public Model() {
        loader = new PuzzleLoader("resources/puzzles.txt");
        history = new Stack<>();
        invalidCells = new ArrayList<>(); 
        loadPuzzle();
        
        // Class invariant check
        assert board != null : "Board should be initialized";
        assert board.getGrid().length == 9 : "Grid must be 9x9";
    }
    
    /**
      Loads a puzzle from PuzzleLoader based on randomPuzzle flag.
      Pre-condition, loader must have at least one puzzle
      Post-condition, board contains the loaded puzzle, history cleared
     */
    public void loadPuzzle() {
        initialGrid = loader.getPuzzle(randomPuzzle);
        assert initialGrid != null : "Failed to load puzzle";
        board = new Board(initialGrid);
        history.clear();
        invalidCells.clear();
        notifyChange();
    }
    
    // This function starts a new game. 
    public void newGame() {
        loadPuzzle();
    }
    
    // It resets board to initial puzzle state. 
    public void reset() {
        board.reset(initialGrid);
        history.clear();
        invalidCells.clear();
        notifyChange();
    }
    
    /*
      The below function will set a cell value if editable and valid.
      Pre-condition, 0 <= row < 9, 0 <= col < 9, 1 <= value <= 9
      Post-condition, if valid, cell is updated and move added to history
      Then it returns true if successful
     */
    public boolean setCell(int row, int col, int value) {
        // pre-condition checking
        assert row >= 0 && row < 9 : "Row out of bounds: " + row;
        assert col >= 0 && col < 9 : "Column out of bounds: " + col;
        assert value >= 1 && value <= 9 : "Invalid value: " + value;
        
        if (board.isFixed(row, col)) return false;
        
        int previous = board.getValue(row, col);
        
        // If validation is enabled, we check if move is valid
        if (validationEnabled && !isValidMove(row, col, value)) {
            return false;
        }
        
        history.push(new Move(row, col, previous));
        board.setValue(row, col, value);
        
        // Updating invalid cells if validation is enabled
        if (validationEnabled) {
            updateInvalidCells();
        }
        
        notifyChange();
        return true;
    }
    
    // This function will clear a cell if editable
    public void clearCell(int row, int col) {
        assert row >= 0 && row < 9 : "Row out of bounds: " + row;
        assert col >= 0 && col < 9 : "Column out of bounds: " + col;
        
        if (!board.isFixed(row, col)) {
            history.push(new Move(row, col, board.getValue(row, col)));
            board.clearCell(row, col);
            
            if (validationEnabled) {
                updateInvalidCells();
            }
            
            notifyChange();
        }
    }
    
    // A functio that helps undo the last move
    public void undo() {
        if (!history.isEmpty()) {
            Move m = history.pop();
            board.setValue(m.row, m.col, m.previousValue);
            
            if (validationEnabled) {
                updateInvalidCells();
            }
            
            notifyChange();
        }
    }
    
    /*
      This function gives one correct hint if hints enabled.
      Post-condition, if hint exists and hintEnabled, one empty cell will get correct value
     */
    public void giveHint() {
        if (!hintEnabled) return;
        
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board.getValue(i, j) == 0 && !board.isFixed(i, j)) {
                    for (int v = 1; v <= 9; v++) {
                        if (isValidMove(i, j, v)) {
                            board.setValue(i, j, v);
                            notifyChange();
                            return;
                        }
                    }
                }
            }
        }
    }
    
    // this function will check if placing a value at (row, col) is valid
    public boolean isValidMove(int row, int col, int value) {
        // Row check
        for (int j = 0; j < 9; j++) {
            if (j != col && board.getValue(row, j) == value) return false;
        }
        
        // Column checking
        for (int i = 0; i < 9; i++) {
            if (i != row && board.getValue(i, col) == value) return false;
        }
        
        // Subgrid checking
        int boxRow = (row / 3) * 3;
        int boxCol = (col / 3) * 3;
        
        for (int i = boxRow; i < boxRow + 3; i++) {
            for (int j = boxCol; j < boxCol + 3; j++) {
                if ((i != row || j != col) && board.getValue(i, j) == value)
                    return false;
            }
        }
        
        return true;
    }
    
    /*
      It updates list of cells that are currently invalid.
      The function is used when validation is enabled.
     */
    private void updateInvalidCells() {
        invalidCells.clear();
        
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                int val = board.getValue(i, j);
                if (val != 0 && !isValidMove(i, j, val)) {
                    invalidCells.add(new int[]{i, j});
                }
            }
        }
    }
    
    // A function that checks if a specific cell is invalid
    public boolean isCellInvalid(int row, int col) {
        if (!validationEnabled) return false;
        
        int val = board.getValue(row, col);
        return val != 0 && !isValidMove(row, col, val);
    }
    
    // this function gets all invalid cells
    public List<int[]> getInvalidCells() {
        return invalidCells;
    }
    
    // this funtion  checks if the puzzle is completed and valid
    public boolean isComplete() {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                int val = board.getValue(i, j);
                if (val == 0 || !isValidMove(i, j, val)) return false;
            }
        }
        return true;
    }
    
    // A function that returns current board state
    public int[][] getGrid() {
        return board.getGrid();
    }
    
    // A function taht checks if cell is pre-filled.
    public boolean isFixed(int r, int c) {
        return board.isFixed(r, c);
    }
    
    // a function to enable or disable validation feedback
    public void setValidationEnabled(boolean flag) {
        validationEnabled = flag;
        if (validationEnabled) {
            updateInvalidCells();
        } else {
            invalidCells.clear();
        }
        notifyChange();
    }
    
    // this functiom will enable or disable hints
    public void setHintEnabled(boolean flag) {
        hintEnabled = flag;
    }
    
    // Setting the puzzle selection mode (random/fixed)
    public void setRandomPuzzle(boolean flag) {
        randomPuzzle = flag;
    }
    
    public boolean isValidationEnabled() {
        return validationEnabled;
    }
    
    public boolean isHintEnabled() {
        return hintEnabled;
    }
    
    public boolean isRandomPuzzle() {
        return randomPuzzle;
    }
    
    // this function will get history size for testing
    public int getHistorySize() {
        return history.size();
    }
    
    // A function tha gets a cell value for testing. */
    public int getCellValue(int row, int col) {
        return board.getValue(row, col);
    }
    
    // Notify observers (View) of changes
    private void notifyChange() {
        setChanged();
        notifyObservers();
    }
}