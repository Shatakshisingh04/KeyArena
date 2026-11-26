package client;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** First screen: the player enters a name and the server IP address. */
public class LoginPanel extends JPanel {

    private static final Color BLUE = new Color(30, 64, 175);

    private final JTextField nameField = new JTextField();
    private final JTextField ipField = new JTextField("localhost");
    private final FlatButton connectButton = new FlatButton("Join Race");
    private final JLabel statusLabel = new JLabel(" ", SwingConstants.CENTER);

    public LoginPanel(final TypingClient frame) {
        setLayout(new GridBagLayout());                 // keeps the card in the centre
        setBackground(new Color(238, 242, 247));

        // the white card
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 210, 225)),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        int row = 0;

        // logo
        JLabel logo = new JLabel(new ImageIcon(AppLogo.create(110)), SwingConstants.CENTER);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 8, 0);
        card.add(logo, c);

        // app name
        JLabel title = new JLabel("KeyArena", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(BLUE);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 2, 0);
        card.add(title, c);

        // subtitle
        JLabel subtitle = new JLabel("Multiplayer Typing Competition", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 25, 0);
        card.add(subtitle, c);

        // name label + field
        c.gridy = row++;
        c.insets = new Insets(0, 0, 5, 0);
        card.add(makeLabel("Your name"), c);
        styleField(nameField);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 15, 0);
        card.add(nameField, c);

        // IP label + field
        c.gridy = row++;
        c.insets = new Insets(0, 0, 5, 0);
        card.add(makeLabel("Server IP address"), c);
        styleField(ipField);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 25, 0);
        card.add(ipField, c);

        // join button 
        connectButton.setFont(new Font("SansSerif", Font.BOLD, 17));
        connectButton.setPreferredSize(new Dimension(320, 46));
        c.gridy = row++;
        c.insets = new Insets(0, 0, 12, 0);
        card.add(connectButton, c);

        // status / error message
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        c.gridy = row++;
        c.insets = new Insets(0, 0, 0, 0);
        card.add(statusLabel, c);

        add(card);   // GridBagLayout centres it

        // events (anonymous inner classes)
        connectButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = nameField.getText().trim();
                String ip = ipField.getText().trim();

                if (name.isEmpty()) {
                    showError("Please enter your name");
                } else if (name.length() > 15) {
                    showError("Name can have at most 15 characters");
                } else if (name.contains(":") || name.contains(",") || name.contains(";")) {
                    showError("Name cannot contain : , or ;");
                } else if (ip.isEmpty()) {
                    showError("Please enter the server IP");
                } else {
                    frame.connectToServer(name, ip);
                }
            }
        });

        // Pressing Enter in either box also clicks the button
        ActionListener enterKey = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                connectButton.doClick();
            }
        };
        nameField.addActionListener(enterKey);
        ipField.addActionListener(enterKey);
    }

    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        label.setForeground(new Color(60, 60, 60));
        return label;
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 16));
        field.setPreferredSize(new Dimension(320, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 190, 205)),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
    }

    public void showError(String message) {
        statusLabel.setForeground(Color.RED);
        statusLabel.setText(message);
    }

    public void showInfo(String message) {
        statusLabel.setForeground(Color.DARK_GRAY);
        statusLabel.setText(message);
    }

    /** Disables the controls while we are trying to connect. */
    public void setBusy(boolean busy) {
        connectButton.setEnabled(!busy);
        nameField.setEnabled(!busy);
        ipField.setEnabled(!busy);
    }
}