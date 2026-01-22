import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;

public class TicTacToeOffline implements ActionListener {
    Random random = new Random();
    JFrame frame = new JFrame();
    JPanel title_panel = new JPanel();
    JPanel button_panel = new JPanel();
    JPanel bottom_panel = new JPanel();
    JLabel textfield = new JLabel();
    JButton[] buttons = new JButton[9];
    JButton resetButton = new JButton("New Game");
    JButton backButton = new JButton("Back");
    boolean player1_turn;
    boolean gameEnded = false;
    TicTacToeHome homeFrame;

    public TicTacToeOffline(TicTacToeHome home) {
        this.homeFrame = home;
        setupGUI();
        firstTurn();
    }

    private void setupGUI() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 900);
        frame.getContentPane().setBackground(new Color(50, 50, 50));
        frame.setLayout(new BorderLayout());
        frame.setVisible(true);

        textfield.setBackground(new Color(25, 25, 25));
        textfield.setForeground(new Color(25, 255, 0));
        textfield.setFont(new Font("Ink Free", Font.BOLD, 75));
        textfield.setHorizontalAlignment(JLabel.CENTER);
        textfield.setText("Tic-Tac-Toe");
        textfield.setOpaque(true);

        title_panel.setLayout(new BorderLayout());
        title_panel.add(textfield);

        button_panel.setLayout(new GridLayout(3, 3, 6, 6));
        button_panel.setBackground(Color.BLACK); // màu line

        for (int i = 0; i < 9; i++) {
            buttons[i] = new JButton("");
            button_panel.add(buttons[i]);
            buttons[i].setFont(new Font("MV Boli", Font.BOLD, 120));
            buttons[i].setFocusable(false);
            buttons[i].addActionListener(this);
            buttons[i].setBackground(new Color(240, 240, 240));
            buttons[i].setContentAreaFilled(true);
            buttons[i].setOpaque(true);
            buttons[i].setBorderPainted(false); // không viền
        }

        resetButton.setUI(new BasicButtonUI());
        resetButton.setFont(new Font("Arial", Font.BOLD, 20));
        resetButton.setFocusable(false);
        resetButton.setFocusPainted(false);
        resetButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        resetButton.addActionListener(e -> resetGame());
        resetButton.setBackground(new Color(0, 170, 0));
        resetButton.setForeground(Color.WHITE);
        resetButton.setOpaque(true);
        resetButton.setContentAreaFilled(true);

        backButton.setUI(new BasicButtonUI());
        backButton.setFont(new Font("Arial", Font.BOLD, 20));
        backButton.setFocusable(false);
        backButton.setFocusPainted(false);
        backButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        backButton.addActionListener(e -> backToHome());
        backButton.setBackground(new Color(70, 130, 200));
        backButton.setForeground(Color.WHITE);
        backButton.setOpaque(true);
        backButton.setContentAreaFilled(true);

        bottom_panel.setLayout(new GridLayout(1, 2, 10, 0));
        bottom_panel.add(backButton);
        bottom_panel.add(resetButton);

        frame.add(title_panel, BorderLayout.NORTH);
        frame.add(button_panel, BorderLayout.CENTER);
        frame.add(bottom_panel, BorderLayout.SOUTH);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameEnded) return;

        for (int i = 0; i < 9; i++) {
            if (e.getSource() == buttons[i]) {
                if (!buttons[i].getText().equals("")) return;

                if (player1_turn) {
                    buttons[i].setForeground(Color.RED);
                    buttons[i].setText("X");
                    textfield.setText("O turn");
                } else {
                    buttons[i].setForeground(Color.BLUE);
                    buttons[i].setText("O");
                    textfield.setText("X turn");
                }

                player1_turn = !player1_turn;
                check();
            }
        }
    }

    public void firstTurn() {
        if (random.nextInt(2) == 0) {
            player1_turn = true;
            textfield.setText("X turn");
        } else {
            player1_turn = false;
            textfield.setText("O turn");
        }
    }


    public void check() {
        if (checkLine("X", 0, 1, 2)) xWins(0, 1, 2);
        else if (checkLine("X", 3, 4, 5)) xWins(3, 4, 5);
        else if (checkLine("X", 6, 7, 8)) xWins(6, 7, 8);
        else if (checkLine("X", 0, 3, 6)) xWins(0, 3, 6);
        else if (checkLine("X", 1, 4, 7)) xWins(1, 4, 7);
        else if (checkLine("X", 2, 5, 8)) xWins(2, 5, 8);
        else if (checkLine("X", 0, 4, 8)) xWins(0, 4, 8);
        else if (checkLine("X", 2, 4, 6)) xWins(2, 4, 6);
        else if (checkLine("O", 0, 1, 2)) oWins(0, 1, 2);
        else if (checkLine("O", 3, 4, 5)) oWins(3, 4, 5);
        else if (checkLine("O", 6, 7, 8)) oWins(6, 7, 8);
        else if (checkLine("O", 0, 3, 6)) oWins(0, 3, 6);
        else if (checkLine("O", 1, 4, 7)) oWins(1, 4, 7);
        else if (checkLine("O", 2, 5, 8)) oWins(2, 5, 8);
        else if (checkLine("O", 0, 4, 8)) oWins(0, 4, 8);
        else if (checkLine("O", 2, 4, 6)) oWins(2, 4, 6);
        else {
            boolean draw = true;
            for (int i = 0; i < 9; i++) {
                if (buttons[i].getText().equals("")) {
                    draw = false;
                    break;
                }
            }
            if (draw) {
                textfield.setText("Draw!");
                gameEnded = true;
            }
        }
    }

    private boolean checkLine(String symbol, int a, int b, int c) {
        return buttons[a].getText().equals(symbol) &&
                buttons[b].getText().equals(symbol) &&
                buttons[c].getText().equals(symbol);
    }


    public void xWins(int a, int b, int c) {
        highlightWin(a, b, c);
        textfield.setText("X Wins!");
        gameEnded = true;
    }

    public void oWins(int a, int b, int c) {
        highlightWin(a, b, c);
        textfield.setText("O Wins!");
        gameEnded = true;
    }




    private void resetGame() {
        gameEnded = false;

        for (int i = 0; i < 9; i++) {
            buttons[i].setBackground(new Color(240, 240, 240));
            buttons[i].setEnabled(true);
            buttons[i].setText("");
            buttons[i].setOpaque(true);
            buttons[i].setContentAreaFilled(true);

        }
        firstTurn();
    }
    private void highlightWin(int a, int b, int c) {
        Color win = new Color(0, 200, 0);
        Color lose = new Color(220, 220, 220);

        for (int i = 0; i < 9; i++) {
            buttons[i].setEnabled(false);
            buttons[i].setBackground(
                    (i == a || i == b || i == c) ? win : lose
            );
        }
    }



    private void backToHome() {
        frame.dispose();
        SwingUtilities.invokeLater(() -> homeFrame.showHome());
    }
}