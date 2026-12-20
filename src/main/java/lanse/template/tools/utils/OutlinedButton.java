package lanse.template.tools.utils;

import javax.swing.*;
import java.awt.*;

public class OutlinedButton extends JButton {
    private Color outlineColor = Color.BLACK;

    public OutlinedButton(String text) {
        super(text);
    }

    public void setOutlineColor(Color c) {
        outlineColor = c;
    }

    public Color getOutlineColor() {
        return outlineColor;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();

        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        FontMetrics fm = g2d.getFontMetrics();
        String str = getText();

        int x = (getWidth() - fm.stringWidth(str)) / 2;
        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();

        drawOutlinedString(g2d, str, x, y, getForeground(), getOutlineColor());

        g2d.dispose();
    }

    public static void drawOutlinedString(Graphics g, String text, int x, int y, Color textColor, Color outlineColor) {
        g.setColor(outlineColor);
        for (int ox = -1; ox <= 1; ox++) {
            for (int oy = -1; oy <= 1; oy++) {
                if (ox == 0 && oy == 0) continue;
                g.drawString(text, x + ox, y + oy);
            }
        }

        g.setColor(textColor);
        g.drawString(text, x, y);
    }
}
