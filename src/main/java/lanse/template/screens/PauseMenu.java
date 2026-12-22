package lanse.template.screens;

import lanse.template.Returner;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Written by Lanse and James
 * <br><br>
 * This class is responsible for showing the screen when you pause the game. You have a bunch of options, and this class
 * also forwards clicks from GamePanel to the current open submenu of pausing. **/
public class PauseMenu extends JComponent {

    private boolean isOpen = false;
    private boolean showingPauseButtons = true;
    private boolean showingSettingsButtons = false;

    private boolean isVisible = true; // are we showing ourselves when open, or is there a submenu (eg. settings)
    private final List<MenuButton> buttons = new ArrayList<>();
    private final SettingsMenu settingsMenu;

    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 50;
    private static final int BUTTON_SPACING = 20;

    public PauseMenu() {
        setOpaque(false);
        setLayout(null);

        // Settings menu returns to the pause menu when closed
        settingsMenu = new SettingsMenu(() -> {
            showingPauseButtons = true;
            showingSettingsButtons = false;
            repaint();
        });

        add(settingsMenu);
        settingsMenu.setVisible(false);

        //FIXME: Add more buttons here!
        buttons.add(new MenuButton("Back", this::handleEscape));
        buttons.add(new MenuButton("Settings", this::handleSettings));
        buttons.add(new MenuButton("Close", Returner::returnToMainMenu));
    }

    public void handleEscape() {
        if (isOpen && showingSettingsButtons){
            showingSettingsButtons = false;
            showingPauseButtons = true;
            repaint();
            return;
        }

        isOpen = !isOpen;
        repaint();
    }

    public void handleSettings() {
        if (!isOpen) return;

        showingPauseButtons = false;
        showingSettingsButtons = true;
        settingsMenu.setVisible(true);

        settingsMenu.repaint();
        repaint();
    }

    protected void drawPauseMenu(Graphics2D g2d, int screenWidth, int screenHeight) {
        if (!isOpen) return;

        if (showingSettingsButtons) {
            settingsMenu.draw(g2d, screenWidth, screenHeight);
        }

        if (showingPauseButtons) {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2d.setColor(new Color(50, 50, 50, 200));
            g2d.fillRect(0, 0, screenWidth, screenHeight);

            int totalHeight = buttons.size() * BUTTON_HEIGHT + (buttons.size() - 1) * BUTTON_SPACING;
            int startX = (screenWidth - BUTTON_WIDTH) / 2;
            int startY = (screenHeight - totalHeight) / 2;

            if (isVisible) {
                for (int i = 0; i < buttons.size(); i++) {
                    MenuButton button = buttons.get(i);
                    int y = startY + i * (BUTTON_HEIGHT + BUTTON_SPACING);

                    g2d.setColor(new Color(58, 58, 58));
                    g2d.fillRoundRect(startX, y, BUTTON_WIDTH, BUTTON_HEIGHT, 12, 12);

                    g2d.setColor(Color.BLACK);
                    g2d.setStroke(new BasicStroke(2));
                    g2d.drawRoundRect(startX, y, BUTTON_WIDTH, BUTTON_HEIGHT, 12, 12);

                    g2d.setColor(Color.WHITE);
                    FontMetrics fm = g2d.getFontMetrics();
                    int textX = startX + (BUTTON_WIDTH - fm.stringWidth(button.label)) / 2;
                    int textY = y + (BUTTON_HEIGHT - fm.getHeight()) / 2 + fm.getAscent();
                    g2d.drawString(button.label, textX, textY);

                    button.bounds.setBounds(startX, y, BUTTON_WIDTH, BUTTON_HEIGHT);
                }
            }
        }
    }

    /**
     * Returns true if it should grab the click event (i.e. is open), otherwise returns false.
     **/
    public boolean handleClick(int mouseX, int mouseY) {
        if (!isOpen()) return false;

        if (showingSettingsButtons){
            return settingsMenu.handleClick(mouseX, mouseY);
        }

        for (MenuButton button : buttons) {
            if (button.bounds.contains(mouseX, mouseY)) {
                button.action.run();
                return true;
            }
        }

        return true;
    }

    public boolean handleDrag(int x, int y) {
        if (!isOpen()) return false;

        if (showingSettingsButtons){
            return settingsMenu.handleDrag(x, y);
        }

        return true;
    }

    public boolean isOpen() {
        return isOpen;
    }

    private static class MenuButton {
        String name;
        String label;
        Runnable action;
        Rectangle bounds = new Rectangle();

        MenuButton(String name, Runnable action) {
            this.name = name;
            this.label = name; //this used to be translations.get(name);
            this.action = action;
        }
    }
}