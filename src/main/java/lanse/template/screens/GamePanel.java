package lanse.template.screens;

import lanse.template.CentralTick;
import lanse.template.tools.FPSCounter;
import lanse.template.tools.TextureKey;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

public class GamePanel extends JPanel implements MouseWheelListener, MouseListener, MouseMotionListener, KeyListener {

    public PauseMenu pauseMenu = new PauseMenu();

    //This class is the main screen class responsible for calling all draw logic for the game,
    // and responsible for mouse listeners like zooming in and out, and moving left and right.

    public GamePanel() {
        setLayout(new BorderLayout());

        addMouseWheelListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);
        addKeyListener(this);

        setFocusable(true);
        requestFocus();
        requestFocusInWindow();

        //Other stuff can be initialized here too!
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        int width = getWidth();
        int height = getHeight();
        int centerX = width / 2;
        int centerY = height / 2;


        //FIXME: Stuff can be drawn here!

        //For example, I am drawing a DARK GRAY background like this:
        g2d.setColor(Color.DARK_GRAY);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        g2d.setColor(Color.WHITE);
        g2d.drawString("Click ESCAPE for Pause menu", centerX - 150, centerY);
        g2d.drawString("FPS: " + FPSCounter.getFPS(), 20, 50);
        g2d.drawString("TPS: " + FPSCounter.getTPS(), 20, 100);

        OtherClass.drawImageRotatingAroundTheCenterOfTheScreenUsingAFunction(g2d, centerX, centerY);

        pauseMenu.drawPauseMenu(g2d, width, height);

        g2d.dispose();

        FPSCounter.frameRendered();
    }

    // If left mouse button pressed, check if a piece is clicked.
    @Override
    public void mousePressed(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) {
            requestFocus();
            requestFocusInWindow();

            int x = e.getX();
            int y = e.getY();

            if (pauseMenu.handleClick(x, y)) return;

            //Click logic can go here
        }
    }

    // If dragging a piece, update its drag position
    @Override
    public void mouseDragged(MouseEvent e) {
        int x = e.getX();
        int y = e.getY();

        if (pauseMenu.handleDrag(x, y)) return;
    }

    // On mouse release, drop the piece or process promotion selection.
    @Override
    public void mouseReleased(MouseEvent e) {
        int x = e.getX();
        int y = e.getY();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_ESCAPE){
            pauseMenu.handleEscape();
        }

        repaint();
    }

    @Override public void mouseWheelMoved(MouseWheelEvent e) {}
    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseMoved(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
    @Override public void keyReleased(KeyEvent keyEvent) {}
    @Override public void keyTyped(KeyEvent keyEvent) {}
}