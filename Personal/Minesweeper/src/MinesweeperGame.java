import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import javax.swing.*;

public class MinesweeperGame {
    private final int ROWS    = MinesweeperSetup.ROWS;
    private final int COLUMNS = MinesweeperSetup.COLUMNS;
    private final int MINES   = MinesweeperSetup.MINES;

    private final JFrame frame      = new JFrame("MinesweeperGame");
    private final JPanel cellsPanel = new JPanel(new GridLayout(ROWS, COLUMNS));

    private JButton[][] cellButtons;
    private boolean[][] minePresent;
    private boolean[][] cellRevealed;
    private boolean[][] cellFlagged;

    private int cellsRemaining;
    private boolean gameOver = false;

    public MinesweeperGame() {
        frame.setExtendedState(Frame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));

        JButton restartBtn = new JButton("Restart Game");
        restartBtn.setPreferredSize(new Dimension(160, 45));
        restartBtn.setFont(new Font("Arial", Font.BOLD, 14));
        buttonPanel.add(restartBtn);
        restartBtn.addActionListener(e -> restartGame());

        JButton changeSetupBtn = new JButton("Change Setup");
        changeSetupBtn.setPreferredSize(new Dimension(160, 45));
        changeSetupBtn.setFont(new Font("Arial", Font.BOLD, 14));
        buttonPanel.add(changeSetupBtn);
        changeSetupBtn.addActionListener(e -> changeSetup());

        frame.add(buttonPanel, BorderLayout.NORTH);

        initializeData();
        initializeBoard();
        setupKeyBindings();

        frame.add(cellsPanel, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    private void setupKeyBindings() {
        JComponent rootPane = frame.getRootPane();
        InputMap inputMap = rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = rootPane.getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "restartAction");
        actionMap.put("restartAction", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) { restartGame(); }
        });
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_S, 0), "setupAction");
        actionMap.put("setupAction", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) { changeSetup(); }
        });
    }

    private void initializeData() {
        cellButtons    = new JButton[ROWS][COLUMNS];
        minePresent    = new boolean[ROWS][COLUMNS];
        cellRevealed   = new boolean[ROWS][COLUMNS];
        cellFlagged    = new boolean[ROWS][COLUMNS];
        cellsRemaining = (ROWS * COLUMNS) - MINES;
        gameOver       = false;
    }

    private void initializeBoard() {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLUMNS; j++) {
                JButton cellButton = new JButton();
                cellButton.setFont(new Font("Arial", Font.BOLD, 16));
                cellButton.setFocusPainted(false);

                final int row = i;
                final int col = j;

                cellButton.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (gameOver) return;
                        if (!cellRevealed[row][col]) {
                            boolean rightClick = SwingUtilities.isRightMouseButton(e) ||
                                                 (SwingUtilities.isLeftMouseButton(e) && e.isControlDown());

                            if (rightClick) handleRightClick(row, col);
                            else            handleLeftClick(row, col);
                        }
                    }
                });
                cellButtons[i][j] = cellButton;
                cellsPanel.add(cellButton);
            }
        }
        placeMines();
    }

    private void placeMines() {
        Random random = new Random();
        int minesPlaced = 0;
        while (minesPlaced < MINES) {
            int r = random.nextInt(ROWS);
            int c = random.nextInt(COLUMNS);
            if (!minePresent[r][c]) {
                minePresent[r][c] = true;
                minesPlaced++;
            }
        }
    }

    private void handleRightClick(int r, int c) {
        if (cellRevealed[r][c]) return;
        cellFlagged[r][c] = !cellFlagged[r][c];
        cellButtons[r][c].setText(cellFlagged[r][c] ? "🚩" : "");
    }

    private void handleLeftClick(int r, int c) {
        if (cellRevealed[r][c] || cellFlagged[r][c]) return;
        if (minePresent[r][c]) {
            triggerGameOver(false);
            return;
        }

        revealCell(r, c);

        if (cellsRemaining == 0) triggerGameOver(true);
    }

    private void revealCell(int r, int c) {
        if (r < 0 || r >= ROWS || c < 0 || c >= COLUMNS || cellRevealed[r][c] || cellFlagged[r][c]) return;
        cellRevealed[r][c] = true;
        cellButtons[r][c].setBorderPainted(false);
        cellsRemaining--;

        int adjacentMines = countAdjacentMines(r, c);
        if (adjacentMines > 0) {
            cellButtons[r][c].setText(String.valueOf(adjacentMines));
            setNumberColor(cellButtons[r][c], adjacentMines);
        } else {
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    revealCell(r + dr, c + dc);
                }
            }
        }
    }

    private int countAdjacentMines(int row, int col) {
        int count = 0;
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                int nr = row + dr;
                int nc = col + dc;
                if (nr >= 0 && nr < ROWS && nc >= 0 && nc < COLUMNS) {
                    if (minePresent[nr][nc]) count++;
                }
            }
        }
        return count;
    }

    private void setNumberColor(JButton button, int count) {
        switch (count) {
            case 1 ->  button.setForeground(Color.BLUE);
            case 2 ->  button.setForeground(new Color(0, 128, 0));
            case 3 ->  button.setForeground(Color.RED);
            case 4 ->  button.setForeground(new Color(32, 0, 128));
            case 5 ->  button.setForeground(new Color(128, 0, 0));
            case 6 ->  button.setForeground(new Color(0, 128, 128));
            case 7 ->  button.setForeground(Color.BLACK);
            case 8 ->  button.setForeground(Color.GRAY);
            default -> button.setForeground(Color.WHITE);
        }
    }

    private void triggerGameOver(boolean won) {
        gameOver = true;
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLUMNS; c++) {
                if (minePresent[r][c]) {
                    cellButtons[r][c].setText("💣");
                }
            }
        }
        String message = won ? "Congratulations, you won!" : "Game Over! You hit a mine.";
        JOptionPane.showMessageDialog(frame, message, "Game Ended", JOptionPane.INFORMATION_MESSAGE);
    }

    private void restartGame() {
        cellsPanel.removeAll();

        initializeData();
        initializeBoard();

        SwingUtilities.invokeLater(() -> {
            cellsPanel.revalidate();
            cellsPanel.repaint();
        });
    }

    private void changeSetup() {
        frame.setExtendedState(JFrame.NORMAL);
        frame.setVisible(false);
        frame.dispose();
        SwingUtilities.invokeLater(() -> SwingUtilities.invokeLater(MinesweeperSetup::new));
    }
}