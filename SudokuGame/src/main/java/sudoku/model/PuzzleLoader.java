package sudoku.model;

import java.io.*;
import java.util.*;

/**
  It loads puzzles from puzzles.txt file.
  It also supports loading from both file system and classpath.
 */
public class PuzzleLoader {
    
    private List<int[][]> puzzles;
    
    public PuzzleLoader(String filename) {
        puzzles = new ArrayList<>();
        loadPuzzles(filename);
    }
    
    private void loadPuzzles(String filename) {
        InputStream inputStream = null;
        
        // trying to load from classpath first
        try {
            inputStream = getClass().getClassLoader().getResourceAsStream(filename);
            if (inputStream == null) {
                // tyy as regular file
                inputStream = new FileInputStream(filename);
            }
        } catch (FileNotFoundException e) {
            System.err.println("Puzzle file not found: " + filename);
            createDefaultPuzzles();
            return;
        }
        
        try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            int puzzleCount = 0;
            
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                // removing any whitespace
                line = line.replaceAll("\\s+", "");
                
                if (line.length() == 81) {
                    int[][] grid = new int[9][9];
                    boolean valid = true;
                    
                    for (int i = 0; i < 81; i++) {
                        int row = i / 9;
                        int col = i % 9;
                        char c = line.charAt(i);
                        
                        if (c >= '0' && c <= '9') {
                            grid[row][col] = Character.getNumericValue(c);
                        } else {
                            valid = false;
                            break;
                        }
                    }
                    
                    if (valid) {
                        puzzles.add(grid);
                        puzzleCount++;
                    }
                }
            }
            
            System.out.println("Loaded " + puzzleCount + " puzzles from " + filename);
            
            if (puzzles.isEmpty()) {
                System.err.println("No valid puzzles found in file. Using default puzzle.");
                createDefaultPuzzles();
            }
            
        } catch (IOException e) {
            System.err.println("Error reading puzzles file: " + e.getMessage());
            createDefaultPuzzles();
        }
    }
    
    private void createDefaultPuzzles() {
        // this one creates a default puzzle incase the puzzle file  doesnt exist
        int[][] defaultPuzzle = {
            {5,3,0,0,7,0,0,0,0},
            {6,0,0,1,9,5,0,0,0},
            {0,9,8,0,0,0,0,6,0},
            {8,0,0,0,6,0,0,0,3},
            {4,0,0,8,0,3,0,0,1},
            {7,0,0,0,2,0,0,0,6},
            {0,6,0,0,0,0,2,8,0},
            {0,0,0,4,1,9,0,0,5},
            {0,0,0,0,8,0,0,7,9}
        };
        puzzles.add(defaultPuzzle);
        System.out.println("Created default puzzle");
    }
    
    public int[][] getPuzzle(boolean random) {
        if (puzzles.isEmpty()) return null;
        
        if (random) {
            Random rand = new Random();
            int[][] puzzle = puzzles.get(rand.nextInt(puzzles.size()));
            return copyGrid(puzzle);
        } else {
            return copyGrid(puzzles.get(0));
        }
    }
    
    private int[][] copyGrid(int[][] source) {
        int[][] copy = new int[9][9];
        for (int i = 0; i < 9; i++) {
            System.arraycopy(source[i], 0, copy[i], 0, 9);
        }
        return copy;
    }
    
    public int getPuzzleCount() {
        return puzzles.size();
    }
}