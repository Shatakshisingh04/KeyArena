package server;

import common.PlayerScore;
import common.Protocol;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * The server: accepts players, sends the paragraph, runs the countdown,
 broadcasts the live ranking and the final scoreboard.
 */
public class TypingServer {

    private int raceTimeLimit = 120;   // seconds, the host can change it with the "time" command
    // Paragraphs (no ':' character, because ':' separates parts of a message)
    private static final String[] PARAGRAPHS = {
        "Java is a popular programming language that is used to build desktop applications, "
        + "web servers and mobile apps. It was designed to be simple, secure and portable, "
        + "so the same program can run on many different computers.",

        "A thread is a small unit of work that runs inside a program. Using many threads, "
        + "a server can talk to several clients at the same time without making any of "
        + "them wait for the others.",

        "Typing fast is a useful skill for every student. With regular practice you will "
        + "improve both your speed and your accuracy, and you will spend less time looking "
        + "at the keyboard while writing your programs.",

        "A socket connects two computers over a network. One program acts as the server "
        + "and waits for a connection, while the other program acts as the client and "
        + "starts the conversation by sending a message."
    };

    private final List<ClientHandler> clients = new ArrayList<>();
    private ServerSocket serverSocket;
    private boolean raceRunning = false;

    // Starting the server

    public void startListening() throws IOException {
        serverSocket = new ServerSocket(Protocol.PORT);
        System.out.println("Server started on port " + Protocol.PORT);
        System.out.println("Players should connect to IP: "
                + InetAddress.getLocalHost().getHostAddress());

        // Anonymous inner class: a thread that keeps accepting new players
        Thread acceptThread = new Thread(new Runnable() {
            @Override
            public void run() {
                while (!serverSocket.isClosed()) {
                    try {
                        Socket socket = serverSocket.accept();
                        new ClientHandler(socket, TypingServer.this).start();
                    } catch (IOException e) {
                        if (!serverSocket.isClosed()) {
                            System.out.println("Error accepting a player: " + e.getMessage());
                        }
                    }
                }
            }
        });
        acceptThread.start();
    }

    public void stop() {
        try {
            serverSocket.close();
        } catch (IOException e) {
            // ignore
        }
    }

    // Managing players

    /** Returns null if the player was added, otherwise the reason for rejecting. */
    public synchronized String addClient(ClientHandler handler) {
        if (raceRunning) {
            return "A race is already running, please wait";
        }
        String newName = handler.getScore().getName();
        for (ClientHandler c : clients) {
            if (c.getScore().getName().equalsIgnoreCase(newName)) {
                return "That name is already taken";
            }
        }
        clients.add(handler);
        System.out.println("Player joined: " + newName + "  (total " + clients.size() + ")");
        return null;
    }

    public synchronized void removeClient(ClientHandler handler) {
        if (clients.remove(handler)) {
            System.out.println("Player left: " + handler.getScore().getName());
        }
    }

    public synchronized int getPlayerCount() {
        return clients.size();
    }

    public synchronized void printPlayers() {
        System.out.println("Players connected: " + clients.size());
        for (ClientHandler c : clients) {
            System.out.println("  - " + c.getScore().getName());
        }
    }
    /** Returns null if the time was set, otherwise the reason it was rejected. */
    public synchronized String setRaceTime(int seconds) {
        if (raceRunning) {
            return "Cannot change the time while a race is running";
        }
        if (seconds < 10 || seconds > 600) {
            return "Time must be between 10 and 600 seconds";
        }
        raceTimeLimit = seconds;
        return null;
    }

    public synchronized int getRaceTime() {
        return raceTimeLimit;
    }

    private synchronized void broadcast(String message) {
        for (ClientHandler c : clients) {
            c.send(message);
        }
    }

    // The race

    /** Returns null if the race started, otherwise the reason it could not start. */
    public synchronized String startRace() {
        if (raceRunning) {
            return "A race is already running";
        }
        if (clients.isEmpty()) {
            return "No players have joined yet";
        }
        raceRunning = true;
        for (ClientHandler c : clients) {
            c.getScore().update(0, 0, 0, false);   // reset scores
        }

        Thread raceThread = new Thread(new Runnable() {
            @Override
            public void run() {
                runRace();
            }
        });
        raceThread.start();
        return null;
    }

    private void runRace() {
        try {
            String text = PARAGRAPHS[new Random().nextInt(PARAGRAPHS.length)];
            broadcast(Protocol.TEXT + Protocol.SEPARATOR + text);

            // Countdown: 5, 4, 3, 2, 1, 0 (0 means GO)
            for (int i = Protocol.COUNTDOWN_SECONDS; i >= 0; i--) {
                broadcast(Protocol.COUNTDOWN + Protocol.SEPARATOR + i);
                if (i > 0) {
                    Thread.sleep(1000);
                }
            }

            // Live ranking until everyone finishes or time runs out
            long endTime = System.currentTimeMillis() + getRaceTime() * 1000L;
            while (System.currentTimeMillis() < endTime && !allFinished()) {
                int secondsLeft = (int) ((endTime - System.currentTimeMillis() + 999) / 1000);
                broadcast(Protocol.TIME + Protocol.SEPARATOR + secondsLeft);
                broadcast(Protocol.RANK + Protocol.SEPARATOR + buildScoreboard());
                Thread.sleep(500);
            }

            broadcast(Protocol.FINAL + Protocol.SEPARATOR + buildScoreboard());
            System.out.println("Race finished.");
        } catch (InterruptedException e) {
            System.out.println("Race was interrupted.");
        } finally {
            synchronized (this) {
                raceRunning = false;
            }
        }
    }

    private synchronized boolean allFinished() {
        for (ClientHandler c : clients) {
            if (!c.getScore().isFinished()) {
                return false;
            }
        }
        return true;
    }

    /** Builds "name,wpm,acc,progress,finished;name2,..." sorted by rank. */
    private synchronized String buildScoreboard() {
        List<PlayerScore> list = new ArrayList<>();
        for (ClientHandler c : clients) {
            list.add(c.getScore());
        }
        Collections.sort(list);   // uses PlayerScore.compareTo

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                sb.append(";");
            }
            sb.append(list.get(i).toString());
        }
        return sb.toString();
    }

    // Main: simple console control 
    @SuppressWarnings("resource")
    public static void main(String[] args) {
        TypingServer server = new TypingServer();
        try {
            server.startListening();
        } catch (IOException e) {
            System.out.println("Could not start server: " + e.getMessage());
            return;
        }

        System.out.println("Commands:  start  |  time <seconds>  |  list  |  quit");
        System.out.println("Race time is " + server.getRaceTime() + " seconds (change with: time 90)");
        Scanner sc = new Scanner(System.in);
        while (true) {
            String cmd = sc.nextLine().trim().toLowerCase();
            if (cmd.equals("start")) {
                String error = server.startRace();
                System.out.println(error == null ? "Race starting... (time limit " + server.getRaceTime() + " seconds)" : "Cannot start: " + error);
            } else if (cmd.startsWith("time")) {
                String[] parts = cmd.split("\\s+");
                if (parts.length < 2) {
                    System.out.println("Current race time: " + server.getRaceTime()+ " seconds. Usage: time 90");
                } else {
                    try {
                        int seconds = Integer.parseInt(parts[1]);
                        String error = server.setRaceTime(seconds);
                        System.out.println(error == null ? "Race time set to " + seconds + " seconds" : "Cannot set time: " + error);
                    } catch (NumberFormatException e) {
                        System.out.println("Please type a number, for example: time 90");
                    }
                }
            } else if (cmd.equals("list")) {
                server.printPlayers();
            } else if (cmd.equals("quit")) {
                server.stop();
                System.exit(0);
            } else {
                System.out.println("Unknown command. Use: start, time <seconds>, list, quit");
            }
        }
    }
}