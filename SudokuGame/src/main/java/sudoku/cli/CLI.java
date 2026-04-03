package sudoku.cli;

import sudoku.model.Model;
import java.util.Scanner;

/**
 * This is the command-line version of Sudoku game.
 * I have implemented FRs for CLI version.
 */
public class CLI {
    
    private static Model model;
    private static Scanner scanner;
    
    public static void main(String[] args) {
        model = new Model();
        scanner = new Scanner(System.in);
        
        System.out.println("Welcome to Sudoku CLI!");
        System.out.println("Type 'help' for commands\n");
        
        // we disable validation for CLI to allow temporary invalid states
        model.setValidationEnabled(false);
        
        while (true) {
            printBoard();
            System.out.print("\nCommand: ");
            String input = scanner.nextLine().trim().toLowerCase();
            
            if (input.equals("exit")) {
                System.out.println("Goodbye!");
                break;
            }
            
            processCommand(input);
            
            if (model.isComplete()) {
                System.out.println("\nCONGRATULATIONS! Puzzle Completed Successfully!");
                System.out.print("Play again? (y/n): ");
                String playAgain = scanner.nextLine().trim().toLowerCase();
                if (playAgain.equals("y")) {
                    model.newGame();
                } else {
                    break;
                }
            }
        }
        
        scanner.close();
    }
    
    private static void processCommand(String input) {
        String[] parts = input.split(" ");
        
        try {
            switch (parts[0]) {
                case "help":
                    printHelp();
                    break;
                    
                case "set":
                    if (parts.length != 4) {
                        System.out.println("Usage: set row col value (0-8 for row/col, 1-9 for value)");
                        return;
                    }
                    int row = Integer.parseInt(parts[1]);
                    int col = Integer.parseInt(parts[2]);
                    int value = Integer.parseInt(parts[3]);
                    
                    if (row < 0 || row > 8 || col < 0 || col > 8) {
                        System.out.println("Row and column must be between 0 and 8");
                        return;
                    }
                    
                    if (value < 1 || value > 9) {
                        System.out.println("Value must be between 1 and 9");
                        return;
                    }
                    
                    if (model.isFixed(row, col)) {
                        System.out.println("Cannot modify pre-filled cell!");
                    } else if (model.setCell(row, col, value)) {
                        System.out.println("Set cell (" + row + "," + col + ") to " + value);
                    } else {
                        System.out.println("Invalid move! (Validation is disabled, but move may break Sudoku rules)");
                    }
                    break;
                    
                case "clear":
                    if (parts.length != 3) {
                        System.out.println("Usage: clear row col");
                        return;
                    }
                    row = Integer.parseInt(parts[1]);
                    col = Integer.parseInt(parts[2]);
                    
                    if (row < 0 || row > 8 || col < 0 || col > 8) {
                        System.out.println("Row and column must be between 0 and 8");
                        return;
                    }
                    
                    if (model.isFixed(row, col)) {
                        System.out.println("Cannot clear pre-filled cell!");
                    } else {
                        model.clearCell(row, col);
                        System.out.println("Cleared cell (" + row + "," + col + ")");
                    }
                    break;
                    
                case "undo":
                    model.undo();
                    System.out.println("Undid last move");
                    break;
                    
                case "hint":
                    model.giveHint();
                    System.out.println("Hint applied!");
                    break;
                    
                case "reset":
                    model.reset();
                    System.out.println("Game reset to initial state");
                    break;
                    
                case "new":
                    model.newGame();
                    System.out.println("New game loaded!");
                    break;
                    
                case "validate":
                    boolean newState = !model.isValidationEnabled();
                    model.setValidationEnabled(newState);
                    System.out.println("Validation " + (newState ? "enabled" : "disabled"));
                    break;
                    
                default:
                    System.out.println("Unknown command. Type 'help' for available commands.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format. Please use integers only.");
        } catch (Exception e) {
            System.out.println("Error processing command: " + e.getMessage());
        }
    }
    
    private static void printBoard() {
        int[][] grid = model.getGrid();
        
        // This line prints column headers with proper spacing
        System.out.println("   0 1 2   3 4 5   6 7 8");
        
        for (int i = 0; i < 9; i++) {
            // then pring horizontal separator every 3 rows except before first row
            if (i % 3 == 0 && i != 0) {
                System.out.println("  -------+-------+-------");
            }
            
            // we print row number and cell values
            System.out.print(i + " ");
            for (int j = 0; j < 9; j++) {
                int val = grid[i][j];
                char displayChar = (val == 0) ? '.' : (char)('0' + val);
                
                System.out.print(displayChar);
                
                // adding space after each cell except last
                if (j < 8) {
                    System.out.print(" ");
                }
                
                // this wil add a vertical separator after every 3 columns but not at the end
                if (j == 2 || j == 5) {
                    System.out.print("|");
                }
            }
            System.out.println();
        }
        
        // Show validation status
        System.out.println();
        if (model.isValidationEnabled()) {
            System.out.println("Validation: ON (invalid cells will be rejected)");
        } else {
            System.out.println("Validation: OFF (temporary invalid states allowed)");
        }
    }
    
    private static void printHelp() {
        System.out.println("\n=== Sudoku CLI Commands ===");
        System.out.println("set row col value  - Set cell value (0-8 for row/col, 1-9 for value)");
        System.out.println("clear row col      - Clear cell");
        System.out.println("undo               - Undo last move");
        System.out.println("hint               - Get a hint");
        System.out.println("reset              - Reset to initial puzzle");
        System.out.println("new                - Load new puzzle");
        System.out.println("validate           - Toggle validation feedback");
        System.out.println("help               - Show this help");
        System.out.println("exit               - Exit game");
        System.out.println("\nNotes:");
        System.out.println("- Pre-filled cells (bold numbers) cannot be modified");
        System.out.println("- Validation prevents invalid moves when ON");
        System.out.println("- Game completes only when all cells are filled correctly\n");
    }
}