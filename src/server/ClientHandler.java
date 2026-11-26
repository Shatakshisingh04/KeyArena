package server;

import common.PlayerScore;
import common.Protocol;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * One ClientHandler thread runs for each connected player.
 * It reads that player's messages and updates the player's score.
 */
public class ClientHandler extends Thread {

    private final Socket socket;
    private final TypingServer server;
    private BufferedReader in;
    private PrintWriter out;
    private PlayerScore score;   // null until the player has joined successfully

    public ClientHandler(Socket socket, TypingServer server) {
        this.socket = socket;
        this.server = server;
    }

    public PlayerScore getScore() {
        return score;
    }

    /** Sends one line of text to this player. */
    public void send(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true); // true = auto flush

            String line;
            while ((line = in.readLine()) != null) {
                handleMessage(line);
            }
        } catch (IOException e) {
            System.out.println("Connection lost with a player.");
        } finally {
            server.removeClient(this);
            try {
                socket.close();
            } catch (IOException e) {
                // nothing more to do
            }
        }
    }

    private void handleMessage(String line) {
        String[] p = line.split(Protocol.SEPARATOR);
        String command = p[0];

        try {
            if (command.equals(Protocol.JOIN)) {
                String name = (p.length > 1) ? p[1].trim() : "";
                name = name.replace(",", "").replace(";", "");
                if (name.isEmpty()) {
                    send(Protocol.ERROR + Protocol.SEPARATOR + "Please enter a valid name");
                    return;
                }
                score = new PlayerScore(name);
                String error = server.addClient(this);
                if (error != null) {
                    send(Protocol.ERROR + Protocol.SEPARATOR + error);
                    score = null;
                }
            } else if (score == null) {
                // player has not joined yet, ignore everything else
                
            } else if (command.equals(Protocol.PROGRESS)) {
                score.update(Integer.parseInt(p[1]), Integer.parseInt(p[2]),
                             Integer.parseInt(p[3]), false);
            } else if (command.equals(Protocol.FINISH)) {
                score.update(Integer.parseInt(p[1]), Integer.parseInt(p[2]), 100, true);
            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("Bad message ignored: " + line);
        }
    }
}