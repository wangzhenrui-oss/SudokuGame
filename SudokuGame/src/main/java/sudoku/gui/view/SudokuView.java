package sudoku.gui.view;

import sudoku.model.Model;
import java.util.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * GUI View for Sudoku, implements Observer.
 * It displays 9x9 grid with sub-grid separation.
 */
public class SudokuView extends JFrame implements Observer {
    
    private Model model;
    private JTextField[][] cells;
    private JPanel gamePanel;
    private JPanel controlPanel;
    private JPanel rightPanel;
    private JPanel virtualKeyboard;
    private JButton[] controlButtons;
    private int selectedRow = -1;
    private int selectedCol = -1;
    
    // Helper method for styled message dialogs
    private void showStyledMessageDialog(Component parent, String message, String title, int messageType) {
        // Create custom colors based on message type
        Color backgroundColor;
        Color buttonColor;
        Color borderColor;
        
        switch (messageType) {
            case JOptionPane.ERROR_MESSAGE:
                backgroundColor = new Color(255, 240, 240);
                buttonColor = new Color(220, 80, 80);
                borderColor = new Color(200, 60, 60);
                break;
            case JOptionPane.WARNING_MESSAGE:
                backgroundColor = new Color(255, 250, 225);
                buttonColor = new Color(255, 180, 60);
                borderColor = new Color(200, 140, 40);
                break;
            case JOptionPane.INFORMATION_MESSAGE:
                backgroundColor = new Color(230, 245, 255);
                buttonColor = new Color(70, 130, 200);
                borderColor = new Color(60, 110, 170);
                break;
            default:
                backgroundColor = new Color(245, 245, 245);
                buttonColor = new Color(100, 100, 100);
                borderColor = new Color(80, 80, 80);
                break;
        }
        
        // Create custom dialog
        JDialog dialog = new JDialog((Frame) parent, title, true);
        dialog.setLayout(new BorderLayout(15, 15));
        
        // Icon panel
        JPanel iconPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        iconPanel.setBackground(backgroundColor);
        
        // Get appropriate icon
        Icon icon = null;
        switch (messageType) {
            case JOptionPane.ERROR_MESSAGE:
                icon = UIManager.getIcon("OptionPane.errorIcon");
                break;
            case JOptionPane.WARNING_MESSAGE:
                icon = UIManager.getIcon("OptionPane.warningIcon");
                break;
            case JOptionPane.INFORMATION_MESSAGE:
                icon = UIManager.getIcon("OptionPane.informationIcon");
                break;
        }
        
        if (icon != null) {
            JLabel iconLabel = new JLabel(icon);
            iconPanel.add(iconLabel);
        }
        
        // Message panel
        JPanel messagePanel = new JPanel(new BorderLayout());
        messagePanel.setBackground(backgroundColor);
        
        JTextArea messageArea = new JTextArea(message);
        messageArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageArea.setEditable(false);
        messageArea.setBackground(backgroundColor);
        messageArea.setForeground(new Color(50, 50, 50));
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setMargin(new Insets(10, 10, 10, 10));
        
        // Set preferred size for message
        messageArea.setColumns(30);
        messageArea.setRows(Math.min(8, Math.max(2, message.split("\n").length)));
        
        messagePanel.add(messageArea, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(backgroundColor);
        
        JButton okButton = new JButton("OK");
        okButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        okButton.setBackground(buttonColor);
        okButton.setForeground(Color.WHITE);
        okButton.setFocusPainted(false);
        okButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1),
            BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        okButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        okButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                okButton.setBackground(buttonColor.darker());
            }
            public void mouseExited(MouseEvent e) {
                okButton.setBackground(buttonColor);
            }
        });
        
        okButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(okButton);
        
        // Combine panels
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBackground(backgroundColor);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(backgroundColor);
        topPanel.add(iconPanel, BorderLayout.WEST);
        topPanel.add(messagePanel, BorderLayout.CENTER);
        
        contentPanel.add(topPanel, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(contentPanel);
        dialog.setUndecorated(true);
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(borderColor, 2));
        
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
    
    private void showStyledConfirmDialog(Component parent, String message, String title, 
                                        int optionType, int messageType, 
                                        Runnable onYes) {
        // Create custom colors
        Color backgroundColor;
        Color confirmColor;
        Color cancelColor;
        Color borderColor;
        
        switch (messageType) {
            case JOptionPane.WARNING_MESSAGE:
                backgroundColor = new Color(255, 250, 225);
                confirmColor = new Color(255, 180, 60);
                cancelColor = new Color(150, 150, 150);
                borderColor = new Color(200, 140, 40);
                break;
            case JOptionPane.QUESTION_MESSAGE:
                backgroundColor = new Color(230, 245, 255);
                confirmColor = new Color(70, 130, 200);
                cancelColor = new Color(150, 150, 150);
                borderColor = new Color(60, 110, 170);
                break;
            default:
                backgroundColor = new Color(245, 245, 245);
                confirmColor = new Color(100, 100, 100);
                cancelColor = new Color(150, 150, 150);
                borderColor = new Color(80, 80, 80);
                break;
        }
        
        JDialog dialog = new JDialog((Frame) parent, title, true);
        dialog.setLayout(new BorderLayout(15, 15));
        
        // Icon panel
        JPanel iconPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        iconPanel.setBackground(backgroundColor);
        
        Icon icon = null;
        switch (messageType) {
            case JOptionPane.WARNING_MESSAGE:
                icon = UIManager.getIcon("OptionPane.warningIcon");
                break;
            case JOptionPane.QUESTION_MESSAGE:
                icon = UIManager.getIcon("OptionPane.questionIcon");
                break;
        }
        
        if (icon != null) {
            JLabel iconLabel = new JLabel(icon);
            iconPanel.add(iconLabel);
        }
        
        // Message panel
        JPanel messagePanel = new JPanel(new BorderLayout());
        messagePanel.setBackground(backgroundColor);
        
        JTextArea messageArea = new JTextArea(message);
        messageArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageArea.setEditable(false);
        messageArea.setBackground(backgroundColor);
        messageArea.setForeground(new Color(50, 50, 50));
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setMargin(new Insets(10, 10, 10, 10));
        
        messageArea.setColumns(30);
        messageArea.setRows(Math.min(8, Math.max(2, message.split("\n").length)));
        
        messagePanel.add(messageArea, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(backgroundColor);
        
        JButton yesButton = new JButton("Yes");
        yesButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        yesButton.setBackground(confirmColor);
        yesButton.setForeground(Color.WHITE);
        yesButton.setFocusPainted(false);
        yesButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1),
            BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        yesButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JButton noButton = new JButton("No");
        noButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        noButton.setBackground(cancelColor);
        noButton.setForeground(Color.WHITE);
        noButton.setFocusPainted(false);
        noButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(cancelColor.darker(), 1),
            BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        noButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effects
        yesButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                yesButton.setBackground(confirmColor.darker());
            }
            public void mouseExited(MouseEvent e) {
                yesButton.setBackground(confirmColor);
            }
        });
        
        noButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                noButton.setBackground(cancelColor.darker());
            }
            public void mouseExited(MouseEvent e) {
                noButton.setBackground(cancelColor);
            }
        });
        
        yesButton.addActionListener(e -> {
            dialog.dispose();
            if (onYes != null) onYes.run();
        });
        
        noButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(yesButton);
        buttonPanel.add(noButton);
        
        // Combine panels
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBackground(backgroundColor);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(backgroundColor);
        topPanel.add(iconPanel, BorderLayout.WEST);
        topPanel.add(messagePanel, BorderLayout.CENTER);
        
        contentPanel.add(topPanel, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(contentPanel);
        dialog.setUndecorated(true);
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(borderColor, 2));
        
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
    
    public SudokuView(Model model) {
        this.model = model;
        this.model.addObserver(this);
        
        setTitle("Sudoku Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));
        
        // Creating the main game panel with sub-grid borders
        createGamePanel();
        
        // Creating the control panel with buttons
        createControlPanel();
        
        // Creating a virtual keyboard
        createVirtualKeyboard();
        
        // Creating right panel to hold control panel and virtual keyboard
        rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.add(controlPanel, BorderLayout.NORTH);
        rightPanel.add(virtualKeyboard, BorderLayout.CENTER);
        
        // Adding panels to frame
        add(gamePanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
        
        // Setting a larger window size
        setSize(1100, 800);
        setMinimumSize(new Dimension(900, 700));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    
    private void createGamePanel() {
    gamePanel = new JPanel(new GridLayout(9, 9));
    gamePanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    gamePanel.setBackground(new Color(245, 245, 245));
    
    cells = new JTextField[9][9];
    int[][] grid = model.getGrid(); // Get initial grid values
    
    for (int i = 0; i < 9; i++) {
        for (int j = 0; j < 9; j++) {
            JTextField tf = new JTextField();
            tf.setHorizontalAlignment(JTextField.CENTER);
            tf.setFont(new Font("Arial", Font.BOLD, 28));
            tf.setEditable(false); // Will be updated via controller
            
            // Add thicker border for sub-grid separation
            int top = (i % 3 == 0) ? 3 : 1;
            int left = (j % 3 == 0) ? 3 : 1;
            int bottom = (i % 3 == 2) ? 3 : 1;
            int right = (j % 3 == 2) ? 3 : 1;
            tf.setBorder(BorderFactory.createMatteBorder(top, left, bottom, right, new Color(80, 80, 80)));
            
            // Set the initial text based on model
            int value = grid[i][j];
            tf.setText(value == 0 ? "" : String.valueOf(value));
            
            // Distinguish pre-filled cells
            if (model.isFixed(i, j)) {
                tf.setBackground(new Color(230, 230, 230));
                tf.setForeground(Color.BLACK);
                tf.setFont(new Font("Arial", Font.BOLD, 28));
            } else {
                tf.setBackground(Color.WHITE);
                tf.setForeground(new Color(0, 100, 200));
                tf.setFont(new Font("Arial", Font.PLAIN, 28));
            }
            
            final int row = i;
            final int col = j;
            tf.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    selectCell(row, col);
                }
            });
            
            cells[i][j] = tf;
            gamePanel.add(tf);
        }
    }
}
    
    private void selectCell(int row, int col) {
        // Reset previous selection
        if (selectedRow != -1 && selectedCol != -1) {
            if (model.isFixed(selectedRow, selectedCol)) {
                cells[selectedRow][selectedCol].setBackground(new Color(230, 230, 230));
            } else if (model.isValidationEnabled() && model.isCellInvalid(selectedRow, selectedCol)) {
                cells[selectedRow][selectedCol].setBackground(new Color(255, 200, 200));
            } else {
                cells[selectedRow][selectedCol].setBackground(Color.WHITE);
            }
        }
        
        selectedRow = row;
        selectedCol = col;
        
        if (!model.isFixed(row, col)) {
            cells[row][col].setBackground(new Color(173, 216, 230)); // Light blue for selection
        }
    }
    
    private void createControlPanel() {
        controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(100, 100, 100), 2),
            "Game Controls",
            TitledBorder.CENTER,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16)));
        controlPanel.setBackground(new Color(250, 250, 250));
        controlPanel.setPreferredSize(new Dimension(250, 280));
        controlPanel.setMaximumSize(new Dimension(250, 280));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        buttonPanel.setBackground(new Color(250, 250, 250));
        
        String[] buttonNames = {"Erase", "Undo", "Hint", "Reset", "New Game", "Validate"};
        controlButtons = new JButton[6];
        
        for (int i = 0; i < buttonNames.length; i++) {
            JButton button = new JButton(buttonNames[i]);
            button.setFont(new Font("Arial", Font.BOLD, 14));
            button.setBackground(new Color(220, 220, 250));
            button.setForeground(Color.BLACK);
            button.setFocusPainted(false);
            button.setPreferredSize(new Dimension(200, 40));
            
            // Adding hover effect
            final JButton btn = button;
            btn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    btn.setBackground(new Color(190, 190, 230));
                }
                public void mouseExited(MouseEvent e) {
                    btn.setBackground(new Color(220, 220, 250));
                }
            });
            
            controlButtons[i] = button;
            buttonPanel.add(button);
        }
        
        // Options panel
        JPanel optionPanel = new JPanel();
        optionPanel.setLayout(new BoxLayout(optionPanel, BoxLayout.Y_AXIS));
        optionPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(100, 100, 100), 1),
            "Game Options",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 12)));
        optionPanel.setBackground(new Color(250, 250, 250));
        
        JCheckBox validationCheck = new JCheckBox("Validation Feedback", model.isValidationEnabled());
        validationCheck.setFont(new Font("Arial", Font.PLAIN, 12));
        validationCheck.setBackground(new Color(250, 250, 250));
        
        JCheckBox hintCheck = new JCheckBox("Enable Hints", model.isHintEnabled());
        hintCheck.setFont(new Font("Arial", Font.PLAIN, 12));
        hintCheck.setBackground(new Color(250, 250, 250));
        
        JCheckBox randomCheck = new JCheckBox("Random Puzzle Selection", model.isRandomPuzzle());
        randomCheck.setFont(new Font("Arial", Font.PLAIN, 12));
        randomCheck.setBackground(new Color(250, 250, 250));
        
        validationCheck.addActionListener(e -> {
            model.setValidationEnabled(validationCheck.isSelected());
            update(null, null);
        });
        hintCheck.addActionListener(e -> model.setHintEnabled(hintCheck.isSelected()));
        randomCheck.addActionListener(e -> {
            model.setRandomPuzzle(randomCheck.isSelected());
            showStyledConfirmDialog(this, 
                "Change puzzle mode? This will start a new game.",
                "Puzzle Mode Change",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                () -> model.newGame());
        });
        
        optionPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        optionPanel.add(validationCheck);
        optionPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        optionPanel.add(hintCheck);
        optionPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        optionPanel.add(randomCheck);
        optionPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        
        controlPanel.add(buttonPanel);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        controlPanel.add(optionPanel);
    }
    
    private void createVirtualKeyboard() {
        virtualKeyboard = new JPanel(new GridLayout(4, 3, 15, 15));
        virtualKeyboard.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(100, 100, 100), 2),
            "Virtual Number Pad",
            TitledBorder.CENTER,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16)));
        virtualKeyboard.setBackground(new Color(240, 248, 255));
        virtualKeyboard.setPreferredSize(new Dimension(300, 350));
        virtualKeyboard.setMaximumSize(new Dimension(300, 350));
        
        // Creating number buttons 1-9 with larger size
        for (int i = 1; i <= 9; i++) {
            final int value = i;
            JButton numButton = new JButton(String.valueOf(i));
            numButton.setFont(new Font("Arial", Font.BOLD, 32));
            numButton.setBackground(new Color(135, 206, 235)); 
            numButton.setForeground(new Color(0, 0, 139)); 
            numButton.setFocusPainted(false);
            numButton.setBorder(BorderFactory.createLineBorder(new Color(70, 130, 180), 2));
            
            // Adding hover effect
            numButton.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    numButton.setBackground(new Color(100, 149, 237)); 
                    numButton.setForeground(Color.WHITE);
                }
                public void mouseExited(MouseEvent e) {
                    numButton.setBackground(new Color(135, 206, 235));
                    numButton.setForeground(new Color(0, 0, 139));
                }
            });
            
            numButton.addActionListener(e -> {
                if (selectedRow != -1 && selectedCol != -1) {
                    if (!model.isFixed(selectedRow, selectedCol)) {
                        model.setCell(selectedRow, selectedCol, value);
                    } else {
                        showStyledMessageDialog(this, 
                            "Cannot modify pre-filled cell!",
                            "Invalid Action",
                            JOptionPane.WARNING_MESSAGE);
                    }
                } else {
                    showStyledMessageDialog(this, 
                        "Please select a cell first!",
                        "No Cell Selected",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            });
            
            virtualKeyboard.add(numButton);
        }
        
        // Adding a Clear button
        JButton clearButton = new JButton("CLEAR");
        clearButton.setFont(new Font("Arial", Font.BOLD, 20));
        clearButton.setBackground(new Color(255, 182, 193)); // Light pink
        clearButton.setForeground(new Color(139, 0, 0)); // Dark red
        clearButton.setFocusPainted(false);
        clearButton.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
        clearButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                clearButton.setBackground(new Color(255, 105, 180)); // Hot pink
                clearButton.setForeground(Color.WHITE);
            }
            public void mouseExited(MouseEvent e) {
                clearButton.setBackground(new Color(255, 182, 193));
                clearButton.setForeground(new Color(139, 0, 0));
            }
        });
        clearButton.addActionListener(e -> {
            if (selectedRow != -1 && selectedCol != -1) {
                if (!model.isFixed(selectedRow, selectedCol)) {
                    model.clearCell(selectedRow, selectedCol);
                } else {
                    showStyledMessageDialog(this, 
                        "Cannot clear pre-filled cell!",
                        "Invalid Action",
                        JOptionPane.WARNING_MESSAGE);
                }
            } else {
                showStyledMessageDialog(this, 
                    "Please select a cell first!",
                    "No Cell Selected",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });
        virtualKeyboard.add(clearButton);
        
        // Adding two empty spaces to maintain 4x3 grid
        JLabel empty1 = new JLabel();
        JLabel empty2 = new JLabel();
        virtualKeyboard.add(empty1);
        virtualKeyboard.add(empty2);
    }
    
    public JTextField[][] getCells() {
        return cells;
    }
    
    public JButton[] getControlButtons() {
        return controlButtons;
    }
    
    public int getSelectedRow() {
        return selectedRow;
    }
    
    public int getSelectedCol() {
        return selectedCol;
    }
    
    public void clearSelection() {
        if (selectedRow != -1 && selectedCol != -1) {
            if (model.isFixed(selectedRow, selectedCol)) {
                cells[selectedRow][selectedCol].setBackground(new Color(230, 230, 230));
            } else if (model.isValidationEnabled() && model.isCellInvalid(selectedRow, selectedCol)) {
                cells[selectedRow][selectedCol].setBackground(new Color(255, 200, 200));
            } else {
                cells[selectedRow][selectedCol].setBackground(Color.WHITE);
            }
            selectedRow = -1;
            selectedCol = -1;
        }
    }
    
    @Override
    public void update(Observable o, Object arg) {
        int[][] grid = model.getGrid();
        
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                cells[i][j].setText(grid[i][j] == 0 ? "" : String.valueOf(grid[i][j]));
                
                // Updating colors based on validation
                if (!model.isFixed(i, j)) {
                    if (model.isValidationEnabled() && model.isCellInvalid(i, j)) {
                        cells[i][j].setBackground(new Color(255, 200, 200)); // Light red for invalid
                        cells[i][j].setForeground(Color.RED);
                    } else if (i == selectedRow && j == selectedCol) {
                        cells[i][j].setBackground(new Color(173, 216, 230)); // Light blue for selection
                        cells[i][j].setForeground(new Color(0, 100, 200));
                    } else {
                        cells[i][j].setBackground(Color.WHITE);
                        cells[i][j].setForeground(new Color(0, 100, 200));
                    }
                    cells[i][j].setFont(new Font("Arial", Font.PLAIN, 28));
                } else {
                    cells[i][j].setBackground(new Color(230, 230, 230));
                    cells[i][j].setForeground(Color.BLACK);
                    cells[i][j].setFont(new Font("Arial", Font.BOLD, 28));
                }
            }
        }
        
        if (model.isComplete()) {
            showStyledMessageDialog(this, 
                "Congratulations! Puzzle Completed Successfully!",
                "Sudoku Complete",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
}