package client;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * Draws the application logo with Java 2D graphics.
 * The same drawing is generated logo.png / icon.ico files.
 */
public class AppLogo {

    private AppLogo() { }

    /** Returns a square logo image of the given size in pixels. */
    public static BufferedImage create(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Color darkBlue = new Color(30, 64, 175);
        Color lightBlue = new Color(14, 165, 233);

        // 1. Rounded background with a blue gradient
        g.setPaint(new GradientPaint(0, 0, darkBlue, size, size, lightBlue));
        g.fillRoundRect(0, 0, size, size, size / 4, size / 4);

        // 2. Three lines on the left
        g.setColor(new Color(255, 255, 255, 150));
        g.setStroke(new BasicStroke(Math.max(1f, size / 28f),
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 3; i++) {
            int y = (int) (size * (0.30 + 0.14 * i));
            g.drawLine((int) (size * 0.07), y, (int) (size * 0.22), y);
        }

        // 3. A white keyboard key with a soft shadow
        int keySize = (int) (size * 0.52);
        int x = (int) (size * 0.30);
        int y = (int) (size * 0.16);
        int arc = size / 6;
        g.setColor(new Color(0, 0, 0, 60));
        g.fillRoundRect(x + size / 50, y + size / 35, keySize, keySize, arc, arc);
        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, keySize, keySize, arc, arc);

        // 4. The letter on the key
        g.setColor(darkBlue);
        g.setFont(new Font("SansSerif", Font.BOLD, (int) (keySize * 0.75)));
        FontMetrics fm = g.getFontMetrics();
        int tx = x + (keySize - fm.stringWidth("K")) / 2;
        int ty = y + (keySize - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString("K", tx, ty);

        // 5. Name at the bottom, skipped for tiny icons
        if (size >= 64) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, (int) (size * 0.13)));
            fm = g.getFontMetrics();
            String name = "KEYARENA";
            g.drawString(name, (size - fm.stringWidth(name)) / 2, (int) (size * 0.90));
        }

        g.dispose();
        return img;
    }
}