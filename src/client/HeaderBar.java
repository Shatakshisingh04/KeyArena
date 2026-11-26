package client;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Blue gradient bar at the top: logo & name on the left, optional components in the middle and right. */
public class HeaderBar extends JPanel {

    public HeaderBar(String title, JComponent center, JComponent right) {
        setLayout(new BorderLayout(15, 0));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));

        JLabel left = new JLabel(title, new ImageIcon(AppLogo.create(44)), SwingConstants.LEFT);
        left.setFont(Theme.bold(22));
        left.setForeground(Color.WHITE);
        left.setIconTextGap(10);
        add(left, BorderLayout.WEST);

        if (center != null) {
            add(center, BorderLayout.CENTER);
        }
        if (right != null) {
            add(right, BorderLayout.EAST);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(new GradientPaint(0, 0, Theme.BLUE, getWidth(), 0, Theme.LIGHT_BLUE));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }
}