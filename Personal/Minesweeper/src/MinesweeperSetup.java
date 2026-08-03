import javax.swing.*;
import java.awt.*;

public class MinesweeperSetup {
    public static int ROWS = 0, COLUMNS = 0, MINES = 0;

    public MinesweeperSetup() {
        JFrame frame = new JFrame("MinesweeperSetup");
        frame.setSize(300, 225);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel dataPanel = new JPanel(new GridLayout(3, 2, 10, 10));

        JLabel rowsText = new JLabel("Rows:");
        JTextField rowsField = new JTextField(15);
        dataPanel.add(rowsText);
        dataPanel.add(rowsField);

        JLabel columnsText = new JLabel("Columns:");
        JTextField columnsField = new JTextField(15);
        dataPanel.add(columnsText);
        dataPanel.add(columnsField);

        JLabel minesText = new JLabel("Mines:");
        JTextField minesField = new JTextField(15);
        dataPanel.add(minesText);
        dataPanel.add(minesField);

        JLabel errorText = new JLabel("");
        errorText.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton startButton = new JButton("Create Game");
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(dataPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(errorText);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(startButton);

        frame.add(panel);
        frame.setVisible(true);

        startButton.addActionListener(e -> {
            try {
                ROWS = Integer.parseInt(rowsField.getText());
                COLUMNS = Integer.parseInt(columnsField.getText());
                MINES = Integer.parseInt(minesField.getText());
                if (MINES > ROWS * COLUMNS)
                    errorText.setText("Error: There are more mines than cells.");
                else if (ROWS < 1 || COLUMNS < 1 || MINES < 0)
                    errorText.setText("Error: An entry is negative.");
                else {
                    new MinesweeperGame();
                    frame.dispose();
                }
            } catch (NumberFormatException ex) {
                errorText.setText("Error: An entry is a non-integer.");
            }
        });
    }

    static void main(String[] args) {
        SwingUtilities.invokeLater(MinesweeperSetup::new);
    }
}