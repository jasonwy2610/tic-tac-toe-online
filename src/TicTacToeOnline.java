import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;

public class TicTacToeOnline implements ActionListener {
    private JFrame frame = new JFrame();
    private JPanel title_panel = new JPanel();
    private JPanel button_panel = new JPanel();
    private JPanel bottom_panel = new JPanel();
    private JLabel textfield = new JLabel();
    private JLabel timerLabel = new JLabel();
    private JButton[] buttons = new JButton[9];
    private JButton resetButton = new JButton("New Game");

    private JTextArea chatArea = new JTextArea();
    private JTextField chatInput = new JTextField();
    private JButton sendButton = new JButton("Send");

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String mySymbol;
    private boolean myTurn = false;
    private boolean gameActive = false;

    private Timer gameTimer;
    private int timeLeft = 10;
    private TicTacToeHome homeFrame;

    private final Color DEFAULT_BTN_BG = new Color(240, 240, 240);
    private final Color WIN_BOARD_BG = new Color(180, 255, 180);
    private final Color LOSE_BOARD_BG = new Color(255, 200, 200);
    private final Color DISABLED_TEXT = new Color(150, 150, 150);


    public TicTacToeOnline(String serverAddress, TicTacToeHome home) {
        this.homeFrame = home;
        setupGUI();
        connectToServer(serverAddress);
        setupTimer();
    }

    private void setupGUI() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 900);
        frame.getContentPane().setBackground(new Color(50, 50, 50));
        frame.setLayout(new BorderLayout());

        textfield.setBackground(new Color(25, 25, 25));
        textfield.setForeground(new Color(25, 255, 0));
        textfield.setFont(new Font("Ink Free", Font.BOLD, 60));
        textfield.setHorizontalAlignment(JLabel.CENTER);
        textfield.setText("Connecting...");
        textfield.setOpaque(true);

        timerLabel.setBackground(new Color(25, 25, 25));
        timerLabel.setForeground(Color.YELLOW);
        timerLabel.setFont(new Font("Arial", Font.BOLD, 30));
        timerLabel.setHorizontalAlignment(JLabel.CENTER);
        timerLabel.setText("10s");
        timerLabel.setOpaque(true);

        title_panel.setLayout(new GridLayout(2, 1));
        title_panel.add(textfield);
        title_panel.add(timerLabel);

        button_panel.setLayout(new GridLayout(3, 3, 6, 6));
        button_panel.setBackground(Color.BLACK);
        button_panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        for (int i = 0; i < 9; i++) {
            buttons[i] = new JButton("");
            button_panel.add(buttons[i]);
            buttons[i].setFont(new Font("MV Boli", Font.BOLD, 100));
            buttons[i].setFocusable(false);
            buttons[i].addActionListener(this);
            buttons[i].setEnabled(false);
            buttons[i].setBorderPainted(false);
            buttons[i].setContentAreaFilled(true);
            buttons[i].setOpaque(true);
            buttons[i].setBackground(new Color(240, 240, 240));

        }

        JPanel chatPanel = new JPanel(new BorderLayout());
        chatPanel.setPreferredSize(new Dimension(300, 0));
        chatPanel.setBackground(new Color(40, 40, 40));
        chatPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel chatTitle = new JLabel("Chat", JLabel.CENTER);
        chatTitle.setForeground(Color.WHITE);
        chatTitle.setFont(new Font("Arial", Font.BOLD, 18));

        chatArea.setEditable(false);
        chatArea.setBackground(new Color(30, 30, 30));
        chatArea.setForeground(Color.WHITE);
        chatArea.setFont(new Font("Arial", Font.PLAIN, 14));
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 100)));

        JPanel inputPanel = new JPanel(new BorderLayout(5, 0));
        inputPanel.setBackground(new Color(40, 40, 40));
        chatInput.setFont(new Font("Arial", Font.PLAIN, 14));
        chatInput.addActionListener(e -> sendChat());

        sendButton.setUI(new BasicButtonUI());
        sendButton.addActionListener(e -> sendChat());
        sendButton.setBackground(new Color(0, 120, 215));
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusable(false);
        sendButton.setFocusPainted(false);
        sendButton.setOpaque(true);
        sendButton.setContentAreaFilled(true);

        inputPanel.add(chatInput, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        chatPanel.add(chatTitle, BorderLayout.NORTH);
        chatPanel.add(scrollPane, BorderLayout.CENTER);
        chatPanel.add(inputPanel, BorderLayout.SOUTH);

        resetButton.setUI(new BasicButtonUI());
        resetButton.setFont(new Font("Arial", Font.BOLD, 20));
        resetButton.setFocusable(false);
        resetButton.setFocusPainted(false);
        resetButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        resetButton.addActionListener(e -> resetGame());
        resetButton.setEnabled(false);
        resetButton.setBackground(new Color(0, 170, 0));
        resetButton.setForeground(Color.WHITE);
        resetButton.setOpaque(true);
        resetButton.setContentAreaFilled(true);

        JButton backButton = new JButton("Back");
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
        frame.add(chatPanel, BorderLayout.EAST);
        frame.add(bottom_panel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    private void setupTimer() {
        gameTimer = new Timer(1000, e -> {
            if (myTurn && gameActive && timeLeft > 0) {
                timeLeft--;
                updateTimerDisplay();

                if (timeLeft == 0) {
                    gameTimer.stop();
                    appendChat("System", "Time out! Turn skipped.");
                    out.println("TIMEOUT");
                }
            }
        });
    }

    private void updateTimerDisplay() {
        timerLabel.setText(timeLeft + "s");

        if (timeLeft <= 3) {
            timerLabel.setForeground(Color.RED);
            timerLabel.setFont(new Font("Arial", Font.BOLD, 35));
        } else if (timeLeft <= 5) {
            timerLabel.setForeground(new Color(255, 165, 0));
            timerLabel.setFont(new Font("Arial", Font.BOLD, 32));
        } else {
            timerLabel.setForeground(Color.YELLOW);
            timerLabel.setFont(new Font("Arial", Font.BOLD, 30));
        }
    }

    private void resetTimer() {
        timeLeft = 10;
        updateTimerDisplay();

        if (myTurn && gameActive) {
            gameTimer.restart();
        } else {
            gameTimer.stop();
        }
    }

    private void sendChat() {
        String message = chatInput.getText().trim();
        if (!message.isEmpty() && out != null) {
            out.println("CHAT:" + message);
            chatInput.setText("");
        }
    }

    private void appendChat(String sender, String message) {
        chatArea.append(sender + ": " + message + "\n");
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }

    private void connectToServer(String serverAddress) {
        try {
            socket = new Socket(serverAddress, 12345);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            new Thread(() -> {
                try {
                    String message;
                    while ((message = in.readLine()) != null) {
                        processMessage(message);
                    }
                } catch (IOException e) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(frame, "Lost connection to server!");
                        backToHome();
                    });
                }
            }).start();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Cannot connect to server!");
            backToHome();
        }
    }

    private void processMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            String[] parts = message.split(":", 3);

            switch (parts[0]) {
                case "PLAYER":
                    mySymbol = parts[1];
                    textfield.setText("You are: " + mySymbol);
                    appendChat("System", "You are player " + mySymbol);
                    break;

                case "START":
                    gameActive = true;
                    for (JButton button : buttons) {
                        button.setEnabled(true);
                    }
                    textfield.setText("Game Start!");
                    appendChat("System", "Game started!");
                    break;

                case "TURN":
                    String currentTurn = parts[1];
                    myTurn = currentTurn.equals(mySymbol);

                    if (myTurn) {
                        textfield.setText("Your turn (" + mySymbol + ")");
                        for (JButton button : buttons) {
                            if (button.getText().isEmpty()) {
                                button.setEnabled(true);
                            }
                        }
                    } else {
                        textfield.setText("Opponent's turn (" + currentTurn + ")");
                    }
                    resetTimer();
                    break;

                case "MOVE":
                    int position = Integer.parseInt(parts[1]);
                    String symbol = parts[2];
                    buttons[position].setText(symbol);
                    buttons[position].setForeground(symbol.equals("X") ?
                            new Color(255, 0, 0) : new Color(0, 0, 255));break;

                case "WIN":
                    gameActive = false;
                    gameTimer.stop();

                    boolean iWin = parts[1].equals(mySymbol);
                    textfield.setText(iWin ? "You Win!" : "You Lose!");
                    appendChat("System", iWin ? "You win!" : "You lose!");

                    resetButton.setEnabled(true);
                    break;

                case "DRAW":
                    gameActive = false;
                    gameTimer.stop();
                    textfield.setText("Draw!");
                    appendChat("System", "Draw!");

                    highlightDraw();
                    resetButton.setEnabled(true);
                    break;


                case "HIGHLIGHT":
                    int a = Integer.parseInt(parts[1]);
                    int b = Integer.parseInt(parts[2].split(":")[0]);
                    int c = Integer.parseInt(parts[2].split(":")[1]);

                    highlightWin(a, b, c);
                    break;

                case "RESET":
                    gameActive = true;
                    myTurn = false;
                    timeLeft = 10;
                    updateTimerDisplay();

                    for (JButton btn : buttons) {
                        btn.setText("");
                        btn.setEnabled(true); // ⛔ chờ TURN từ server
                        btn.setBackground(DEFAULT_BTN_BG);
                    }

                    textfield.setText("Waiting for turn...");
                    resetButton.setEnabled(false);
                    break;


                case "CHAT":
                    appendChat("Player " + parts[1], parts[2]);
                    break;


            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!myTurn || !gameActive) return;

        for (int i = 0; i < 9; i++) {
            if (e.getSource() == buttons[i] && buttons[i].getText().isEmpty()) {
                buttons[i].setText(mySymbol);
                buttons[i].setForeground(
                        mySymbol.equals("X") ? Color.RED : Color.BLUE
                );

                out.println("MOVE:" + i);
                break;
            }
        }
    }

    private void resetGame() {
        out.println("RESET");
    }

    private void backToHome() {
        frame.dispose();
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        if (gameTimer != null) {
            gameTimer.stop();
        }
        SwingUtilities.invokeLater(() -> homeFrame.showHome());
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
    private void highlightDraw() {
        Color draw = new Color(220, 220, 220);
        for (JButton btn : buttons) {
            btn.setEnabled(false);
            btn.setBackground(draw);
        }
    }




    public static void main(String[] args) {
        String serverAddress = JOptionPane.showInputDialog(
                null,
                "Enter server IP address:\n(localhost or 192.168.x.x)",
                "Connect",
                JOptionPane.QUESTION_MESSAGE
        );

        if (serverAddress != null && !serverAddress.isEmpty()) {
            new TicTacToeOnline(serverAddress, null);
        } else {
            System.exit(0);
        }
    }
}