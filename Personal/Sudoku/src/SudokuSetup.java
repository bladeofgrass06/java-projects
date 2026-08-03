import javax.swing.*;
import java.awt.*;

public class SudokuSetup extends JFrame {
    public SudokuSetup() {
        setTitle("SudokuSetup");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(350, 200);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));

        JPanel topGroup = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JLabel label = new JLabel("Enter number of given numbers:");
        JTextField textField = new JTextField(5);
        topGroup.add(label);
        topGroup.add(textField);

        JPanel bottomGroup = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton startButton = new JButton("Create Board");
        bottomGroup.add(startButton);

        mainPanel.add(Box.createVerticalGlue());
        mainPanel.add(topGroup);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(bottomGroup);
        mainPanel.add(Box.createVerticalGlue());

        add(mainPanel);

        startButton.addActionListener(e -> {
            try {
                int clues = Integer.parseInt(textField.getText().trim());
                if (clues < 1 || clues > 81) {
                    JOptionPane.showMessageDialog(SudokuSetup.this,
                            "Please enter a number between 1 and 81.",
                            "Invalid Input", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                dispose();
                SwingUtilities.invokeLater(() -> new SudokuGame(clues).setVisible(true));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(SudokuSetup.this,
                        "Please enter a valid integer.",
                        "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SudokuSetup().setVisible(true));
    }
}