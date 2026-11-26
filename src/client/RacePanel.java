package client;

import common.PlayerScore;
import common.Protocol;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextPane;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

/** The race screen: header, live stats, paragraph, typing area and live ranking. */
public class RacePanel extends JPanel {

    private final TypingClient frame;

    private final JLabel countdownLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel timeLabel = new JLabel("Time left: --", SwingConstants.RIGHT);
    private final JLabel wpmLabel = new JLabel("0", SwingConstants.CENTER);
    private final JLabel accuracyLabel = new JLabel("100%", SwingConstants.CENTER);
    private final JLabel progressLabel = new JLabel("0%", SwingConstants.CENTER);
    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JTextPane paragraphPane = new JTextPane();
    private final JTextArea typingArea = new JTextArea(5, 30);
    private final DefaultTableModel tableModel;
    private final Timer timer;

    // text styles for the paragraph
    private final SimpleAttributeSet normalStyle = new SimpleAttributeSet();
    private final SimpleAttributeSet correctStyle = new SimpleAttributeSet();
    private final SimpleAttributeSet wrongStyle = new SimpleAttributeSet();
    private final SimpleAttributeSet currentStyle = new SimpleAttributeSet();

    private String paragraph = "";
    private String myName = "";
    private long startTime;
    private boolean racing = false;
    private int wpm = 0;
    private int accuracy = 100;
    private int progress = 0;

    public RacePanel(TypingClient frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);

        // text styles 
        StyleConstants.setForeground(correctStyle, new Color(26, 143, 26));
        StyleConstants.setForeground(wrongStyle, new Color(204, 0, 0));
        StyleConstants.setBackground(wrongStyle, new Color(255, 208, 208));
        StyleConstants.setBackground(currentStyle, new Color(255, 224, 102));

        // header: logo + name, countdown in the middle, time left on the right
        countdownLabel.setFont(Theme.bold(24));
        countdownLabel.setForeground(Color.WHITE);
        timeLabel.setFont(Theme.bold(20));
        timeLabel.setForeground(Color.WHITE);
        add(new HeaderBar("KeyArena", countdownLabel, timeLabel), BorderLayout.NORTH);

        // body
        JPanel body = new JPanel(new BorderLayout(15, 15));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        add(body, BorderLayout.CENTER);

        // stat cards + progress bar
        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setOpaque(false);
        stats.add(makeStatCard("WORDS PER MINUTE", wpmLabel));
        stats.add(makeStatCard("ACCURACY", accuracyLabel));
        stats.add(makeStatCard("PROGRESS", progressLabel));

        progressBar.setForeground(Theme.GREEN);
        progressBar.setPreferredSize(new Dimension(0, 14));

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(stats, BorderLayout.CENTER);
        top.add(progressBar, BorderLayout.SOUTH);

        // paragraph
        paragraphPane.setEditable(false);
        paragraphPane.setFocusable(false);          // typing box keeps the keyboard focus
        paragraphPane.setFont(Theme.plain(22));
        paragraphPane.setMargin(new Insets(10, 12, 10, 12));
        JScrollPane paragraphScroll = new JScrollPane(paragraphPane);
        paragraphScroll.setBorder(Theme.titled("Type this paragraph"));

        // typing area
        typingArea.setLineWrap(true);
        typingArea.setWrapStyleWord(true);
        typingArea.setFont(Theme.plain(22));
        typingArea.setMargin(new Insets(10, 12, 10, 12));
        typingArea.setTransferHandler(null);        // blocks copy-paste cheating
        typingArea.setEnabled(false);               // locked until GO
        JScrollPane typingScroll = new JScrollPane(typingArea);
        typingScroll.setBorder(Theme.titled("Your typing"));
        typingScroll.setPreferredSize(new Dimension(500, 150));

        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.setOpaque(false);
        left.add(top, BorderLayout.NORTH);
        left.add(paragraphScroll, BorderLayout.CENTER);
        left.add(typingScroll, BorderLayout.SOUTH);
        body.add(left, BorderLayout.CENTER);

        // live ranking table
        String[] columns = {"#", "Name", "WPM", "Acc %", "Progress"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        Theme.styleTable(table);
        Theme.applyRowRenderer(table, 1);
        table.getColumnModel().getColumn(0).setMaxWidth(35);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(Theme.titled("Live Ranking"));
        tableScroll.setPreferredSize(new Dimension(380, 400));
        body.add(tableScroll, BorderLayout.EAST);

        // events
        typingArea.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                onTyping();
            }
        });

        // Every 0.5 second: refresh our own stats and send them to the server
        timer = new Timer(500, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshStats();
                frame.send(Protocol.PROGRESS + Protocol.SEPARATOR + wpm + Protocol.SEPARATOR+ accuracy + Protocol.SEPARATOR + progress);
            }
        });
    }

    /** A white card with a small caption and a big number. */
    private JPanel makeStatCard(String caption, JLabel value) {
        JPanel card = new JPanel(new BorderLayout(0, 2));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        JLabel cap = new JLabel(caption, SwingConstants.CENTER);
        cap.setFont(Theme.bold(11));
        cap.setForeground(Theme.MUTED);

        value.setFont(Theme.bold(30));
        value.setForeground(Theme.BLUE);

        card.add(cap, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    public void setPlayerName(String name) {
        this.myName = name;
    }

    // Called by TypingClient when the server sends something

    /** TEXT message: a new race is about to begin. */
    public void prepare(String text) {
        timer.stop();
        racing = false;
        paragraph = text;
        wpm = 0;
        accuracy = 100;
        progress = 0;
        typingArea.setText("");
        typingArea.setEnabled(false);
        paragraphPane.setText(text);
        tableModel.setRowCount(0);
        countdownLabel.setText("Get ready...");
        timeLabel.setText("Time left: --");
        timeLabel.setForeground(Color.WHITE);
        refreshStats();
    }

    /** COUNTDOWN message: 5, 4, 3, 2, 1, 0. */
    public void setCountdown(int seconds) {
        if (seconds > 0) {
            countdownLabel.setText("Starting in " + seconds);
        } else {
            countdownLabel.setText("GO! Start typing!");
            startTyping();
        }
    }

    /** TIME message: time left in the race, turns light red in the last 10 seconds. */
    public void setTimeLeft(int seconds) {
        timeLabel.setText(String.format("Time left: %d:%02d", seconds / 60, seconds % 60));
        timeLabel.setForeground(seconds <= 10 ? new Color(255, 130, 130) : Color.WHITE);
    }

    /** RANK message: update the ranking table. */
    public void updateRanking(String data) {
        tableModel.setRowCount(0);
        if (data.isEmpty()) {
            return;
        }
        String[] rows = data.split(";");
        for (int i = 0; i < rows.length; i++) {
            try {
                PlayerScore s = PlayerScore.fromString(rows[i]);
                String name = s.getName().equals(myName) ? s.getName() + " (you)" : s.getName();
                String status = s.isFinished() ? "Finished" : s.getProgress() + "%";
                tableModel.addRow(new Object[]{i + 1, name, s.getWpm(), s.getAccuracy(), status});
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                // ignore a damaged row
            }
        }
    }

    /** FINAL message: the race has ended. */
    public void raceOver(String data) {
        racing = false;
        timer.stop();
        typingArea.setEnabled(false);
        countdownLabel.setText("Race over!");
        updateRanking(data);
    }

    public void stopTimer() {
        timer.stop();
        racing = false;
    }

    // Typing logic

    private void startTyping() {
        racing = true;
        startTime = System.currentTimeMillis();
        typingArea.setEnabled(true);
        typingArea.requestFocusInWindow();
        timer.start();
    }

    /** Runs after every key press. */
    private void onTyping() {
        if (!racing) {
            return;
        }
        String typed = typingArea.getText().replace("\n", "");
        if (typed.length() > paragraph.length()) {
            typed = typed.substring(0, paragraph.length());
        }
        if (!typed.equals(typingArea.getText())) {
            typingArea.setText(typed);
        }
        refreshStats();
        if (typed.length() == paragraph.length()) {
            finishRace();
        }
    }

    private void finishRace() {
        racing = false;
        timer.stop();
        typingArea.setEnabled(false);
        countdownLabel.setText("You finished! Waiting for others...");
        frame.send(Protocol.FINISH + Protocol.SEPARATOR + wpm + Protocol.SEPARATOR + accuracy);
    }

    /** Calculates WPM, accuracy and progress, then updates the cards, bar and colours. */
    private void refreshStats() {
        String typed = typingArea.getText();

        int correct = 0;
        for (int i = 0; i < typed.length() && i < paragraph.length(); i++) {
            if (typed.charAt(i) == paragraph.charAt(i)) {
                correct++;
            }
        }

        accuracy = typed.isEmpty() ? 100 : correct * 100 / typed.length();
        progress = paragraph.isEmpty() ? 0 : typed.length() * 100 / paragraph.length();

        if (racing) {
            long elapsed = Math.max(System.currentTimeMillis() - startTime, 1000); // at least 1 second
            double minutes = elapsed / 60000.0;
            wpm = (int) Math.round((correct / 5.0) / minutes);
        }

        wpmLabel.setText(String.valueOf(wpm));
        accuracyLabel.setText(accuracy + "%");
        progressLabel.setText(progress + "%");
        progressBar.setValue(progress);

        // accuracy colour: green = good, orange = ok, red = poor
        if (accuracy >= 95) {
            accuracyLabel.setForeground(Theme.GREEN);
        } else if (accuracy >= 85) {
            accuracyLabel.setForeground(new Color(234, 138, 0));
        } else {
            accuracyLabel.setForeground(Theme.RED);
        }

        colourParagraph(typed);
    }

    /** Green = correct, red = wrong, yellow = the next letter to type. */
    private void colourParagraph(String typed) {
        StyledDocument doc = paragraphPane.getStyledDocument();
        doc.setCharacterAttributes(0, paragraph.length(), normalStyle, true);

        int n = Math.min(typed.length(), paragraph.length());
        for (int i = 0; i < n; i++) {
            if (typed.charAt(i) == paragraph.charAt(i)) {
                doc.setCharacterAttributes(i, 1, correctStyle, false);
            } else {
                doc.setCharacterAttributes(i, 1, wrongStyle, false);
            }
        }
        if (n < paragraph.length()) {
            doc.setCharacterAttributes(n, 1, currentStyle, false);
        }
    }
}