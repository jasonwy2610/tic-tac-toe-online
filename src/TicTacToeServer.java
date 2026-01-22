import java.io.*;
import java.net.*;
import java.util.*;

public class TicTacToeServer {
    private static final int PORT = 12345;
    private static List<ClientHandler> clients = new ArrayList<>();
    private static String[] board = new String[9];
    private static boolean player1Turn = true;
    private static boolean gameOver = false;

    public static void main(String[] args) {
        System.out.println("🎮 Tic Tac Toe Server đang chạy trên port " + PORT + "...");
        initBoard();

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (clients.size() < 2) {
                Socket socket = serverSocket.accept();
                ClientHandler client = new ClientHandler(socket, clients.size() + 1);
                clients.add(client);
                client.start();
                System.out.println("✅ Player " + clients.size() + " đã kết nối!");

                if (clients.size() == 2) {
                    System.out.println("🎮 Game bắt đầu!");
                    broadcast("START");
                    broadcast("TURN:X");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void initBoard() {
        Arrays.fill(board, "");
    }

    private static synchronized void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    private static synchronized boolean makeMove(int position, String symbol) {
        if (gameOver || !board[position].isEmpty()) {
            return false;
        }

        board[position] = symbol;
        broadcast("MOVE:" + position + ":" + symbol);

        if (checkWin(symbol)) {
            broadcast("WIN:" + symbol);
            gameOver = true;
            return true;
        }

        if (checkDraw()) {
            broadcast("DRAW");
            gameOver = true;
            return true;
        }

        player1Turn = !player1Turn;
        broadcast("TURN:" + (player1Turn ? "X" : "O"));
        return true;
    }


    private static boolean checkWin(String symbol) {
        int[][] winConditions = {
                {0,1,2}, {3,4,5}, {6,7,8},
                {0,3,6}, {1,4,7}, {2,5,8},
                {0,4,8}, {2,4,6}
        };

        for (int[] condition : winConditions) {
            if (board[condition[0]].equals(symbol) &&
                    board[condition[1]].equals(symbol) &&
                    board[condition[2]].equals(symbol)) {
                broadcast("HIGHLIGHT:" + condition[0] + ":" + condition[1] + ":" + condition[2]);
                return true;
            }
        }
        return false;
    }

    private static boolean checkDraw() {
        for (String cell : board) {
            if (cell.isEmpty()) return false;
        }
        return true;
    }

    private static synchronized void handleTimeout() {
        if (gameOver) return;
        player1Turn = !player1Turn;
        broadcast("TURN:" + (player1Turn ? "X" : "O"));
    }

    static class ClientHandler extends Thread {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private int playerNumber;
        private String symbol;

        public ClientHandler(Socket socket, int playerNumber) {
            this.socket = socket;
            this.playerNumber = playerNumber;
            this.symbol = playerNumber == 1 ? "X" : "O";
        }

        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                out.println("PLAYER:" + symbol);

                String message;
                while ((message = in.readLine()) != null) {
                    if (message.startsWith("MOVE:")) {
                        int position = Integer.parseInt(message.split(":")[1]);

                        if ((player1Turn && symbol.equals("X")) || (!player1Turn && symbol.equals("O"))) {
                            makeMove(position, symbol);
                        }
                    } else if (message.equals("RESET")) {
                        initBoard();
                        gameOver = false;
                        player1Turn = true;
                        broadcast("RESET");
                        broadcast("TURN:X");
                        System.out.println("🔄 Game reset!");
                    }  else if (message.startsWith("CHAT:")) {
                        String chatMsg = message.substring(5);
                        broadcast("CHAT:" + symbol + ":" + chatMsg);
                    } else if (message.equals("TIMEOUT")) {
                        // Client báo hết giờ
                        if ((player1Turn && symbol.equals("X")) || (!player1Turn && symbol.equals("O"))) {
                            handleTimeout();
                        }
                    }
                }
            } catch (IOException e) {
                System.out.println("❌ Player " + playerNumber + " ngắt kết nối");
            } finally {
                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                clients.remove(this);
            }
        }

        public void sendMessage(String message) {
            out.println(message);
        }
    }
}