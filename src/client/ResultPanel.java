package client;

import common.PlayerScore;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Final screen: header, winner card, full scoreboard, Play Again and Exit buttons. */
public class ResultPanel extends JPanel {

    private final JLabel winnerLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel myResultLabel = new JLabel(" ", SwingConstants.CENTER);
    private final DefaultTableModel tableModel;
    private String myName = "";

    public ResultPanel(final TypingClient frame) {
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);

        // header
        JLabel title = new JLabel("Final Scoreboard", SwingConstants.CENTER);
        title.setFont(Theme.bold(24));
        title.setForeground(Color.WHITE);
        add(new HeaderBar("KeyArena", title, null), BorderLayout.NORTH);

        // body
        JPanel body = new JPanel(new BorderLayout(0, 15));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));
        add(body, BorderLayout.CENTER);

        // winner card
        winnerLabel.setFont(Theme.bold(26));
        winnerLabel.setForeground(Theme.GREEN);
        myResultLabel.setFont(Theme.plain(16));
        myResultLabel.setForeground(Theme.MUTED);

        JPanel winnerCard = new JPanel(new GridLayout(2, 1, 0, 4));
        winnerCard.setBackground(Color.WHITE);
        winnerCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(14, 10, 14, 10)));
        winnerCard.add(winnerLabel);
        winnerCard.add(myResultLabel);
        body.add(winnerCard, BorderLayout.NORTH);

        // scoreboard table
        String[] columns = {"Rank", "Name", "WPM", "Accuracy %", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        Theme.styleTable(table);
        table.setRowHeight(36);
        table.setFont(Theme.plain(16));

        // gold, silver, bronze for the top three, bold for your own row
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, false, false, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);

                if (row == 0) {
                    setBackground(new Color(255, 236, 153));     // gold
                } else if (row == 1) {
                    setBackground(new Color(226, 232, 240));     // silver
                } else if (row == 2) {
                    setBackground(new Color(245, 205, 165));     // bronze
                } else {
                    setBackground(Color.WHITE);
                }
                setForeground(Theme.TEXT);

                boolean mine = String.valueOf(t.getValueAt(row, 1)).endsWith("(you)");
                setFont(getFont().deriveFont(mine ? Font.BOLD : Font.PLAIN));
                return this;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        body.add(scroll, BorderLayout.CENTER);

        // buttons
        FlatButton playAgainButton = new FlatButton("Play Again", Theme.BLUE);
        FlatButton exitButton = new FlatButton("Exit", Theme.MUTED);
        playAgainButton.setPreferredSize(new Dimension(160, 44));
        exitButton.setPreferredSize(new Dimension(160, 44));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        buttons.setOpaque(false);
        buttons.add(playAgainButton);
        buttons.add(exitButton);
        body.add(buttons, BorderLayout.SOUTH);

        playAgainButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.playAgain();
            }
        });
        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.exitApp();
            }
        });
    }

    public void setPlayerName(String name) {
        this.myName = name;
    }

    /** Fills the table from the FINAL message: "name,wpm,acc,progress,finished" */
    public void showResults(String data) {
        tableModel.setRowCount(0);

        List<PlayerScore> list = new ArrayList<>();
        if (!data.isEmpty()) {
            for (String row : data.split(";")) {
                try {
                    list.add(PlayerScore.fromString(row));
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                    // ignore a damaged row
                }
            }
        }

        myResultLabel.setText(" ");
        for (int i = 0; i < list.size(); i++) {
            PlayerScore s = list.get(i);
            boolean mine = s.getName().equals(myName);
            String name = mine ? s.getName() + " (you)" : s.getName();
            String status = s.isFinished() ? "Finished" : "Stopped at " + s.getProgress() + "%";
            tableModel.addRow(new Object[]{rankText(i), name, s.getWpm(), s.getAccuracy(), status});

            if (mine) {
                myResultLabel.setText("You finished #" + (i + 1) + " with " + s.getWpm()+ " WPM and " + s.getAccuracy() + "% accuracy");
            }
        }

        if (list.isEmpty()) {
            winnerLabel.setText("No results");
        } else if (list.get(0).isFinished()) {
            winnerLabel.setText("Winner: " + list.get(0).getName() + " (" + list.get(0).getWpm() + " WPM)");
        } else {
            winnerLabel.setText("Time is up! Nobody finished the paragraph.");
        }
    }

    private String rankText(int index) {
        int n = index + 1;
        if (n == 1) {
            return "1st";
        } else if (n == 2) {
            return "2nd";
        } else if (n == 3) {
            return "3rd";
        }
        return n + "th";
    }
}