package client;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

/** A rounded, flat button that gets lighter when the mouse is over it. */
public class FlatButton extends JButton {

    private final Color normal;
    private final Color hover;
    private boolean over = false;

    public FlatButton(String text) {
        this(text, Theme.BLUE);
    }

    public FlatButton(String text, Color color) {
        super(text);
        this.normal = color;
        this.hover = color.brighter();

        setForeground(Color.WHITE);
        setFont(Theme.bold(16));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);   // we paint the background ourselves
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Anonymous inner class & adapter class
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                over = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                over = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (!isEnabled()) {
            g2.setColor(new Color(160, 170, 190));
        } else {
            g2.setColor(over ? hover : normal);
        }
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
        g2.dispose();
        super.paintComponent(g);       // draws the text on top
    }
}