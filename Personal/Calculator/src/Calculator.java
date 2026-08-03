/*
    Finished (for now)

    Potential things to add:
        - Powers
        - Square root
        - Trigonometric functions
        - Constants (pi, e, etc.)
 */

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

private static final JFrame frame = new JFrame("Calculator");

private static final JPanel textPanel = new JPanel();
private static final JTextField textField = new JTextField(15);

private static final JPanel buttonPanel = new JPanel(new GridLayout(4, 4, 5, 5));

private static final JPanel equalsPanel = new JPanel();
private static final JButton equalsButton = new JButton("=");

public static String equation = "";

void main() {
    frame.setSize(240, 400);
    frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    frame.setLayout(new BorderLayout(10, 10));

    textPanel.setBorder(new EmptyBorder(10, 20, 0, 20));
    textPanel.setLayout(new BorderLayout());
    textField.setEditable(false);
    textPanel.add(textField, BorderLayout.CENTER);
    frame.add(textPanel, BorderLayout.NORTH);

    buttonPanel.setBorder(new EmptyBorder(10, 20, 10, 20));
    buttonPanel.setLayout(new GridLayout(5, 4));

    String[] symbols = {
            "(", ")", "Del", "Clr",
            "7", "8", "9", " + ",
            "4", "5", "6", " - ",
            "1", "2", "3", " * ",
            ".", "0", "-", " / "
    };

    for (String symbol : symbols) {
        JButton symbolButton = new JButton(symbol);
        buttonPanel.add(symbolButton, BorderLayout.CENTER);

        symbolButton.addActionListener(e -> {
            if (symbol.equals("Clr")) equation = "";
            else if (symbol.equals("Del")) equation = equation.substring(0, equation.length() - 1);
            else equation += symbol;
            textField.setText(equation);
        });
    }

    frame.add(buttonPanel, BorderLayout.CENTER);

    equalsPanel.setBorder(new EmptyBorder(0, 20, 20, 20));
    equalsPanel.setLayout(new BorderLayout());
    equalsPanel.add(equalsButton, BorderLayout.CENTER);
    frame.add(equalsPanel, BorderLayout.SOUTH);

    frame.setLocationRelativeTo(null);
    frame.setVisible(true);

    equalsButton.addActionListener(e -> {
        try {
            ArrayList<String> tokens = tokenize(equation);

            ArrayList<String> postfix = infixToPostfix(tokens);

            double result = evaluatePostfix(postfix);

            equation = "";
            textField.setText(String.valueOf(result));
        } catch (Exception ex) {
            equation = "";
            textField.setText("Error: Calculation failed!");
        }
    });
}

private static ArrayList<String> tokenize(String input) {
    ArrayList<String> tokens = new ArrayList<>();
    StringBuilder numberBuffer = new StringBuilder();

    for (int i = 0; i < input.length(); i++) {
        char ch = input.charAt(i);

        if (Character.isWhitespace(ch)) continue;

        if (Character.isDigit(ch) || ch == '.') numberBuffer.append(ch);

        else if (ch == '-') {

            boolean isNegativeSign = tokens.isEmpty() ||
                    isOperator(tokens.getLast()) ||
                    tokens.getLast().equals("(");

            if (isNegativeSign && numberBuffer.isEmpty())
                numberBuffer.append(ch);
            else {
                flushBuffer(numberBuffer, tokens);
                tokens.add("-");
            }
        } else if (isOperator(String.valueOf(ch)) || ch == '(' || ch == ')') {
            flushBuffer(numberBuffer, tokens);
            tokens.add(String.valueOf(ch));
        }
    }
    flushBuffer(numberBuffer, tokens);
    return tokens;
}

private static void flushBuffer(StringBuilder buffer, ArrayList<String> tokens) {
    if (!buffer.isEmpty()) {
        tokens.add(buffer.toString());
        buffer.setLength(0);
    }
}

private static ArrayList<String> infixToPostfix(ArrayList<String> tokens) {
    ArrayList<String> output = new ArrayList<>();
    Stack<String> operatorStack = new Stack<>();

    for (String token : tokens) {
        if (token.equals("(")) {
            operatorStack.push(token);
        } else if (token.equals(")")) {
            while (!operatorStack.isEmpty() && !operatorStack.peek().equals("(")) {
                output.add(operatorStack.pop());
            }
            if (operatorStack.isEmpty()) {
                equation = "";
                textField.setText("Error: invalid syntax!");
                throw new IllegalArgumentException("Mismatched parentheses.");
            }
            operatorStack.pop();
        } else if (isOperator(token)) {
            while (!operatorStack.isEmpty() && precedence(operatorStack.peek()) >= precedence(token)) {
                output.add(operatorStack.pop());
            }
            operatorStack.push(token);
        } else output.add(token);
    }

    while (!operatorStack.isEmpty()) {
        String op = operatorStack.pop();
        if (op.equals("(") || op.equals(")")) {
            equation = "";
            textField.setText("Error: invalid syntax!");
            throw new IllegalArgumentException("Mismatched parentheses.");
        }
        output.add(op);
    }
    return output;
}

private static double evaluatePostfix(ArrayList<String> postfixTokens) {
    Stack<Double> valueStack = new Stack<>();

    for (String token : postfixTokens) {
        if (isOperator(token)) {
            if (valueStack.size() < 2) {
                equation = "";
                textField.setText("Error: invalid syntax!");
                throw new IllegalArgumentException("Invalid expression.");
            }
            double num2 = valueStack.pop();
            double num1 = valueStack.pop();
            valueStack.push(applyOp(token, num1, num2));
        } else {
            valueStack.push(Double.parseDouble(token));
        }
    }

    if (valueStack.size() != 1) {
        equation = "";
        textField.setText("Error: invalid syntax!");
        throw new IllegalArgumentException("Invalid expression layout.");
    }
    return valueStack.pop();
}

private static int precedence(String op) {
    if (op.equals("+") || op.equals("-")) return 1;
    if (op.equals("*") || op.equals("/")) return 2;
    return -1;
}

private static boolean isOperator(String token) {
    return token.equals("+") || token.equals("-") || token.equals("*") || token.equals("/");
}

private static double applyOp(String op, double a, double b) {
    switch (op) {
        case "+":
            return a + b;
        case "-":
            return a - b;
        case "*":
            return a * b;
        case "/":
            equation = "";
            textField.setText("Error: Divide by 0!");
            if (b == 0) throw new ArithmeticException("Division by zero!");
            return a / b;
        default:
            return 0;
    }
}