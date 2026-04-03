# Sudoku Game (Java)

## Features
- GUI (Swing) and CLI versions.
- MVC pattern used for GUI.
- Undo, Reset, Hint, and New Puzzle supported.
- Validation feedback and pre-filled cells distinction.
- Puzzles loaded from `resources/puzzles.txt`.
- Command-line friendly for CLI version.

## Compilation and Execution (Windows CMD)

### Compile the project:
```bash
javac -d bin src\main\java\sudoku\model\*.java src\main\java\sudoku\cli\*.java src\main\java\sudoku\gui\view\*.java src\main\java\sudoku\gui\controller\*.java src\main\java\sudoku\gui\main\*.java
```

---

## Running the game
### Run CLI version:
 ```java -cp "bin;resources" sudoku.cli.CLI```

### Run GUI version:
 ```java -cp "bin;resources" sudoku.gui.main.GUIMain```

---

## Running with maven
  ```mvn exec:java -Dexec.mainClass="sudoku.cli.CLI"```
  
  ```mvn exec:java -Dexec.mainClass="sudoku.gui.main.GUIMain"```

---

## Junit Test
  ```mvn test``` 
