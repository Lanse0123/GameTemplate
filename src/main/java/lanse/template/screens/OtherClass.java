package lanse.template.screens;

import lanse.template.CentralTick;
import lanse.template.tools.TextureKey;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

public class OtherClass {

    private static final BufferedImage texture = TextureKey.getTexture("imaTexture.png");

    public static void drawImageRotatingAroundTheCenterOfTheScreenUsingAFunction(Graphics2D g2d, int centerX, int centerY) {
        double angle = CentralTick.tickCount * 0.02;

        AffineTransform oldTransform = g2d.getTransform();

        g2d.rotate(angle, centerX, centerY);

        g2d.drawImage(texture, centerX, centerY + 100, null);

        g2d.setTransform(oldTransform);
    }
}
