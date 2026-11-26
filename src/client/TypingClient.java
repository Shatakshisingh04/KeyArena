package client;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.ImageIcon;
import javax.swing.JProgressBar;
import common.Protocol;
import java.awt.Image;
import java.util.ArrayList;
import java.util.List;
import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/** Main window. Switches between screens using a CardLayout. */
public class TypingClient extends JFrame implements MessageListener {

    private final CardLayout cards = new CardLayout();
    private final JPanel container = new JPanel(cards);
    private final LoginPanel loginPanel;
    private final RacePanel racePanel;
    private final ResultPanel resultPanel;
    private final JLabel waitingLabel = new JLabel("", SwingConstants.CENTER);
    private NetworkConnection connection;

    public TypingClient() {
        setTitle("KeyArena - Multiplayer Typing Race");

        // Window and taskbar icon (Windows picks the best size from the list)
        List<Image> icons = new ArrayList<>();
        icons.add(AppLogo.create(16));
        icons.add(AppLogo.create(32));
        icons.add(AppLogo.create(64));
        icons.add(AppLogo.create(128));
        setIconImages(icons);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        loginPanel = new LoginPanel(this);
        racePanel = new RacePanel(this);
        resultPanel = new ResultPanel(this);

        JPanel waitingPanel = new JPanel(new GridBagLayout());
        waitingPanel.setBackground(Theme.BACKGROUND);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.insets = new Insets(10, 0, 10, 0);

        g.gridy = 0;
        waitingPanel.add(new JLabel(new ImageIcon(AppLogo.create(130))), g);

        waitingLabel.setFont(Theme.bold(22));
        waitingLabel.setForeground(Theme.TEXT);
        g.gridy = 1;
        waitingPanel.add(waitingLabel, g);

        JProgressBar waitingBar = new JProgressBar();
        waitingBar.setIndeterminate(true);            // moving bar = "please wait"
        waitingBar.setPreferredSize(new Dimension(300, 10));
        g.gridy = 2;
        waitingPanel.add(waitingBar, g);

        container.add(loginPanel, "LOGIN");
        container.add(waitingPanel, "WAIT");
        container.add(racePanel, "RACE");
        container.add(resultPanel, "RESULT");
        add(container);
        cards.show(container, "LOGIN");

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApp();
            }
        });
    }

    /** Called by LoginPanel. Connects in a background thread so the window never freezes. */
    public void connectToServer(final String name, final String host) {
        loginPanel.setBusy(true);
        loginPanel.showInfo("Connecting...");

        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                final NetworkConnection c = new NetworkConnection();
                c.setListener(TypingClient.this);
                try {
                    c.connect(host, Protocol.PORT);
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            connection = c;
                            racePanel.setPlayerName(name);
                            resultPanel.setPlayerName(name);
                            waitingLabel.setText("Connected as " + name + ". Waiting for the host to start...");
                            cards.show(container, "WAIT");
                            c.send(Protocol.JOIN + Protocol.SEPARATOR + name);
                        }
                    });
                } catch (IOException ex) {
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            loginPanel.setBusy(false);
                            loginPanel.showError("Could not connect. Check the IP and that the server is running.");
                        }
                    });
                }
            }
        });
        t.start();
    }

    /** Used by RacePanel to send a message to the server. */
    public void send(String message) {
        if (connection != null) {
            connection.send(message);
        }
    }

    /** Play Again button: stay connected and wait for the host to start the next race. */
    public void playAgain() {
        waitingLabel.setText("Waiting for the host to start the next race...");
        cards.show(container, "WAIT");
    }

    /** Exit button and window close button. */
    public void exitApp() {
        if (connection != null) {
            connection.close();
        }
        dispose();
        System.exit(0);
    }

    private void backToLogin(String message) {
        racePanel.stopTimer();
        if (connection != null) {
            connection.close();
            connection = null;
        }
        loginPanel.setBusy(false);
        loginPanel.showError(message);
        cards.show(container, "LOGIN");
    }

    // MessageListener methods (called on the Swing thread)

    @Override
    public void onMessage(String line) {
        String[] parts = line.split(Protocol.SEPARATOR, 2);   // split at the first ':' only
        String command = parts[0];
        String data = (parts.length > 1) ? parts[1] : "";

        if (command.equals(Protocol.ERROR)) {
            backToLogin(data);
        } else if (command.equals(Protocol.TEXT)) {
            racePanel.prepare(data);
            cards.show(container, "RACE");
        } else if (command.equals(Protocol.COUNTDOWN)) {
            try {
                racePanel.setCountdown(Integer.parseInt(data));
            } catch (NumberFormatException e) {
                System.out.println("Bad countdown value: " + data);
            }
        } else if (command.equals(Protocol.TIME)) {
            try {
                racePanel.setTimeLeft(Integer.parseInt(data));
            } catch (NumberFormatException e) {
                System.out.println("Bad time value: " + data);
            }
        } else if (command.equals(Protocol.RANK)) {
            racePanel.updateRanking(data);
        } else if (command.equals(Protocol.FINAL)) {
            racePanel.raceOver(data);          // stops the timer and locks typing
            resultPanel.showResults(data);
            cards.show(container, "RESULT");
        }
    }

    @Override
    public void onDisconnected() {
        JOptionPane.showMessageDialog(this, "Connection to the server was lost.",
                "Disconnected", JOptionPane.ERROR_MESSAGE);
        backToLogin("Disconnected from server");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new TypingClient().setVisible(true);
            }
        });
    }
}