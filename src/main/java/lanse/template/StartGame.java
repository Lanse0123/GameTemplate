package lanse.template;

import lanse.template.screens.GamePanel;
import lanse.template.screens.MainMenu;

import javax.swing.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Written by Lanse and James
 * <br><br>
 * This class starts the game. **/
public class StartGame {

    public static void startGame(JFrame frame) {
        SwingUtilities.invokeLater(() -> {
            try {
                //FIXME: Other startup logic can go here!

                Main.gamePanel = new GamePanel();

                Main.mainMenuIsActive = false;
                if (frame != null){
                    MainMenu.hideToggleUIButton();
                    frame.setContentPane(Main.gamePanel);

                    frame.revalidate();
                    frame.repaint();

                    frame.setVisible(true);

                    Main.gamePanel.requestFocusInWindow();
                }

                CentralTick.isGameActive = true;

            } catch (Exception e) {
                Returner.returnToMainMenu();
                SwingUtilities.invokeLater(() -> Logger.getGlobal().log(Level.WARNING, "Error starting game: returning to main menu", e));
            }
        });
    }
}
