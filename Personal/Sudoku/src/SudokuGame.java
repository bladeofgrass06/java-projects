import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class SudokuGame extends JFrame {
    private final int cluesCount;
    private final int[][] solution = new int[9][9];
    private final int[][] initialBoard = new int[9][9];
    private final SudokuCell[][] cells = new SudokuCell[9][9];
    private SudokuCell focusedCell = null;

    private final JButton checkButton;
    private final JCheckBox notesCheckBox;

    private boolean isPuzzleCompleted = false;

    public SudokuGame(int cluesCount) {
        this.cluesCount = cluesCount;
        setTitle("SudokuGame");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(650, 700);
        setLocationRelativeTo(null);

        generateSudoku();

        JPanel utilityPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        checkButton = new JButton("Check Solution");
        notesCheckBox = new JCheckBox("Notes Mode");
        JButton newGameButton = new JButton("New Game");

        checkButton.setFocusable(false);
        notesCheckBox.setFocusable(false);
        newGameButton.setFocusable(false);

        utilityPanel.add(checkButton);
        utilityPanel.add(notesCheckBox);
        utilityPanel.add(newGameButton);

        JPanel boardContainer = new JPanel(new GridBagLayout());
        boardContainer.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JPanel boardPanel = getJPanel();

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                boolean isGiven = initialBoard[row][col] != 0;
                cells[row][col] = new SudokuCell(row, col, isGiven);
                if (isGiven) cells[row][col].setValue(initialBoard[row][col]);
                boardPanel.add(cells[row][col]);
            }
        }

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.NONE;
        boardContainer.add(boardPanel, gbc);

        setLayout(new BorderLayout());
        add(utilityPanel, BorderLayout.NORTH);
        add(boardContainer, BorderLayout.CENTER);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (focusedCell == null || focusedCell.isGiven || isPuzzleCompleted) return;

                int keyCode = e.getKeyCode();
                char keyChar = e.getKeyChar();

                if (keyChar >= '1' && keyChar <= '9') {
                    int num = keyChar - '0';
                    if (notesCheckBox.isSelected()) focusedCell.toggleNote(num);
                    else {
                        focusedCell.clearNotes();
                        focusedCell.setValue(num);
                    }
                } else if (keyCode == KeyEvent.VK_BACK_SPACE) {
                    if (notesCheckBox.isSelected()) focusedCell.clearNotes();
                    else {
                        focusedCell.clearNotes();
                        focusedCell.setValue(0);
                    }
                }
            }
        });
        setFocusable(true);

        checkButton.addActionListener(e -> {
            if (isPuzzleCompleted) return;

            checkButton.setOpaque(true);
            checkButton.setBorderPainted(false);

            if (validateEntireBoardAlgorithmically()) {
                isPuzzleCompleted = true;
                checkButton.setBackground(Color.GREEN);
                checkButton.setForeground(Color.BLACK);
                checkButton.setText("Puzzle Completed!");
            } else {
                Color origBg = checkButton.getBackground();
                Color origFg = checkButton.getForeground();
                String origText = checkButton.getText();

                checkButton.setBackground(Color.RED);
                checkButton.setForeground(Color.WHITE);
                checkButton.setText("Incorrect Solution");

                Timer timer = new Timer(1500, evt -> {
                    if (!isPuzzleCompleted) {
                        checkButton.setBackground(origBg);
                        checkButton.setForeground(origFg);
                        checkButton.setBorderPainted(true);
                        checkButton.setText(origText);
                    }
                });
                timer.setRepeats(false);
                timer.start();
            }
            SudokuGame.this.requestFocusInWindow();
        });

        newGameButton.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new SudokuSetup().setVisible(true));
        });

        utilityPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (focusedCell != null) {
                    focusedCell.updateCellBorders(false);
                    focusedCell = null;
                }
                SudokuGame.this.requestFocusInWindow();
            }
        });

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) { boardPanel.revalidate(); }
        });
    }

    private JPanel getJPanel() {
        JPanel boardPanel = new JPanel(new GridLayout(9, 9)) {
            @Override
            public Dimension getPreferredSize() {
                Container parent = getParent();
                if (parent != null) {
                    int w = parent.getWidth();
                    int h = parent.getHeight() - 20;
                    int size = Math.max(0, Math.min(w, h));
                    return new Dimension(size, size);
                }
                return super.getPreferredSize();
            }
        };

        boardPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 4));
        return boardPanel;
    }

    private boolean validateEntireBoardAlgorithmically() {
        for (int r = 0; r < 9; r++) {
            boolean[] seen = new boolean[10];
            for (int c = 0; c < 9; c++) {
                int val = cells[r][c].getValue();
                if (val < 1 || val > 9 || seen[val]) return false;
                seen[val] = true;
            }
        }
        for (int c = 0; c < 9; c++) {
            boolean[] seen = new boolean[10];
            for (int r = 0; r < 9; r++) {
                int val = cells[r][c].getValue();
                if (val < 1 || val > 9 || seen[val]) return false;
                seen[val] = true;
            }
        }
        for (int blockRow = 0; blockRow < 9; blockRow += 3) {
            for (int blockCol = 0; blockCol < 9; blockCol += 3) {
                boolean[] seen = new boolean[10];
                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 3; c++) {
                        int val = cells[blockRow + r][blockCol + c].getValue();
                        if (val < 1 || val > 9 || seen[val]) return false;
                        seen[val] = true;
                    }
                }
            }
        }
        return true;
    }

    private void generateSudoku() {
        fillDiagonalBlocks();
        solveSudoku(0, 0);

        for (int i = 0; i < 9; i++) {
            System.arraycopy(solution[i], 0, initialBoard[i], 0, 9);
        }

        Random rand = new Random();
        int toRemove = 81 - cluesCount;
        while (toRemove > 0) {
            int r = rand.nextInt(9);
            int c = rand.nextInt(9);
            if (initialBoard[r][c] != 0) {
                initialBoard[r][c] = 0;
                toRemove--;
            }
        }
    }

    private void fillDiagonalBlocks() { for (int i = 0; i < 9; i += 3) fillBlock(i, i); }

    private void fillBlock(int row, int col) {
        Random rand = new Random();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int num;
                do num = rand.nextInt(9) + 1;
                while (!isBlockSafe(row, col, num));
                solution[row + i][col + j] = num;
            }
        }
    }

    private boolean isBlockSafe(int row, int col, int num) {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (solution[row + i][col + j] == num) return false;
            }
        }
        return true;
    }

    private boolean isSafe(int row, int col, int num) {
        for (int x = 0; x < 9; x++) if (solution[row][x] == num) return false;
        for (int x = 0; x < 9; x++) if (solution[x][col] == num) return false;
        int sRow = row - row % 3, sCol = col - col % 3;
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (solution[i + sRow][j + sCol] == num) return false;
        return true;
    }

    private boolean solveSudoku(int row, int col) {
        if (row == 8 && col == 9) return true;
        if (col == 9) { row++; col = 0; }
        if (solution[row][col] != 0) return solveSudoku(row, col + 1);

        for (int num = 1; num <= 9; num++) {
            if (isSafe(row, col, num)) {
                solution[row][col] = num;
                if (solveSudoku(row, col + 1)) return true;
                solution[row][col] = 0;
            }
        }
        return false;
    }

    private class SudokuCell extends JPanel {
        private final int row, col;
        private final boolean isGiven;
        private int value = 0;
        private final boolean[] notes = new boolean[10];

        private final JLabel valueLabel;
        private final JLabel[] noteLabels = new JLabel[10];

        public SudokuCell(int row, int col, boolean isGiven) {
            this.row = row;
            this.col = col;
            this.isGiven = isGiven;

            setLayout(new CardLayout());

            valueLabel = new JLabel("", SwingConstants.CENTER);
            if (isGiven) valueLabel.setFont(new Font("Arial", Font.BOLD, 22));
            else         valueLabel.setFont(new Font("Arial", Font.PLAIN, 22));

            JPanel notesPanel = new JPanel(new GridLayout(3, 3));
            notesPanel.setOpaque(false);
            for (int i = 1; i <= 9; i++) {
                noteLabels[i] = new JLabel("", SwingConstants.CENTER);
                noteLabels[i].setFont(new Font("Arial", Font.PLAIN, 12));
                noteLabels[i].setForeground(Color.DARK_GRAY);
                notesPanel.add(noteLabels[i]);
            }

            add(valueLabel, "Value");
            add(notesPanel, "Notes");
            showLayout("Value");

            updateCellBorders(false);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (isPuzzleCompleted) return;
                    if (focusedCell != null) {
                        focusedCell.updateCellBorders(false);
                    }
                    focusedCell = SudokuCell.this;
                    focusedCell.updateCellBorders(true);
                    SudokuGame.this.requestFocusInWindow();
                }
            });
        }

        public void setValue(int val) {
            this.value = val;
            valueLabel.setText(val == 0 ? "" : String.valueOf(val));
            showLayout("Value");
        }

        public int getValue() { return value; }

        public void toggleNote(int num) {
            this.value = 0;
            valueLabel.setText("");
            notes[num] = !notes[num];
            noteLabels[num].setText(notes[num] ? String.valueOf(num) : "");
            showLayout("Notes");
        }

        public void clearNotes() {
            for (int i = 1; i <= 9; i++) {
                notes[i] = false;
                noteLabels[i].setText("");
            }
        }

        private void showLayout(String name) {
            CardLayout cl = (CardLayout) getLayout();
            cl.show(this, name);
        }

        public void updateCellBorders(boolean hasFocus) {
            int topThickness = (row == 0) ? 0 : 3;
            int leftThickness = (col == 0) ? 0 : 3;

            Color topColor = (row % 3 == 0) ? Color.BLACK : Color.LIGHT_GRAY;
            Color leftColor = (col % 3 == 0) ? Color.BLACK : Color.LIGHT_GRAY;

            if (hasFocus) {
                setBackground(new Color(225, 240, 255));

                Border focusBorder = BorderFactory.createMatteBorder(
                        topThickness > 0 ? 3 : 0, leftThickness > 0 ? 3 : 0,0, 0,
                        new Color(0, 120, 215)
                );
                setBorder(focusBorder);
            } else {
                setBackground(Color.WHITE);

                Border finalBorder = new javax.swing.border.MatteBorder(
                        topThickness, leftThickness, 0, 0, Color.BLACK
                ) {
                    @Override
                    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                        Graphics2D g2d = (Graphics2D) g.create();

                        if (topThickness > 0) {
                            g2d.setColor(topColor);
                            g2d.fillRect(x, y, width, topThickness);
                        }
                        if (leftThickness > 0) {
                            g2d.setColor(leftColor);
                            g2d.fillRect(x, y, leftThickness, height);
                        }
                        g2d.dispose();
                    }
                };
                setBorder(finalBorder);
            }
            repaint();
        }
    }
}