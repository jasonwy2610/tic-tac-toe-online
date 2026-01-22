import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

public class TicTacToeHome extends JFrame {

    private JPanel mainPanel;
    private JLabel logoLabel;
    private JButton playButton;
    private JButton offlineButton;
    private JButton onlineButton;
    private boolean menuExpanded = false;

    public TicTacToeHome() {
        setupGUI();
    }

    private void setupGUI() {
        setTitle("Tic Tac Toe");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel with gradient background
        mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth(), h = getHeight();

                // Gradient background
                GradientPaint gp = new GradientPaint(0, 0, new Color(30, 30, 50), 0, h, new Color(60, 60, 90));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        mainPanel.setLayout(null);

        // Logo
        logoLabel = new JLabel("TIC TAC TOE");
        logoLabel.setFont(new Font("Arial Black", Font.BOLD, 70));
        logoLabel.setForeground(new Color(255, 215, 0));
        logoLabel.setHorizontalAlignment(JLabel.CENTER);
        logoLabel.setBounds(100, 80, 600, 100);
        logoLabel.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(5, 5, 5, 5),
                new LineBorder(new Color(255, 215, 0, 50), 3, true)
        ));

        // Play button
        playButton = createStyledButton("PLAY GAME", new Color(0, 200, 100));
        playButton.setBounds(250, 250, 300, 70);
        playButton.addActionListener(e -> toggleMenu());

        // Offline button
        offlineButton = createStyledButton("Offline", new Color(100, 150, 250));
        offlineButton.setBounds(250, 340, 300, 60);
        offlineButton.setVisible(false);
        offlineButton.addActionListener(e -> startOfflineGame());

        // Online button
        onlineButton = createStyledButton("Online", new Color(255, 100, 100));
        onlineButton.setBounds(250, 420, 300, 60);
        onlineButton.setVisible(false);
        onlineButton.addActionListener(e -> startOnlineGame());

        // Add components
        mainPanel.add(logoLabel);
        mainPanel.add(playButton);
        mainPanel.add(offlineButton);
        mainPanel.add(onlineButton);

        // Footer
        JLabel footerLabel = new JLabel("Made with love by Huy");
        footerLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        footerLabel.setForeground(new Color(200, 200, 200));
        footerLabel.setHorizontalAlignment(JLabel.CENTER);
        footerLabel.setBounds(0, 530, 800, 30);
        mainPanel.add(footerLabel);

        add(mainPanel);
        setVisible(true);
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 26));
        button.setForeground(Color.BLACK); // CHỮ RÕ
        button.setBackground(bgColor);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false); // RẤT QUAN TRỌNG
        button.setOpaque(false);

        // Custom paint để Swing không phá màu
        button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                // không vẽ border
            }
        };

        button.setFont(new Font("Arial", Font.BOLD, 26));
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }



    private void toggleMenu() {
        if (!menuExpanded) {
            playButton.setBounds(250, 250, 300, 60);
            offlineButton.setVisible(true);
            onlineButton.setVisible(true);
            playButton.setText("CLOSE");
            playButton.setBackground(new Color(200, 50, 50));
            menuExpanded = true;
        } else {
            playButton.setBounds(250, 250, 300, 70);
            offlineButton.setVisible(false);
            onlineButton.setVisible(false);
            playButton.setText("PLAY GAME");
            playButton.setBackground(new Color(0, 200, 100));
            menuExpanded = false;
        }
    }

    private void startOfflineGame() {
        setVisible(false);
        SwingUtilities.invokeLater(() -> new TicTacToeOffline(this));
    }

    private void startOnlineGame() {
        String serverAddress = JOptionPane.showInputDialog(
                this,
                "Enter server IP address:\n(localhost or 192.168.x.x)",
                "Connect Online",
                JOptionPane.QUESTION_MESSAGE
        );

        if (serverAddress != null && !serverAddress.isEmpty()) {
            setVisible(false);
            SwingUtilities.invokeLater(() -> new TicTacToeOnline(serverAddress, this));
        }
    }

    public void showHome() {
        if (menuExpanded) {
            toggleMenu();
        }
        setVisible(true);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> new TicTacToeHome());
    }
}