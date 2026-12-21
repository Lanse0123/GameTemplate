package lanse.template;

import javax.swing.*;

/** Written by Lanse and James
 * <br><br>
 * This class resets the game data when you return to the main menu. **/
public class Returner {

    public static boolean isReturningToMainMenu = false;
    public static long timeStartedReturning = System.currentTimeMillis();

    //Class broken up from a large main class, responsible for returning you to the main menu, and resetting a lot
    // of values that should not be full.

    public static void clearGameData() {
        CentralTick.isGameActive = false;
        CentralTick.changeTickRateTo(CentralTick.DEFAULT_TICK_RATE);
        CentralTick.tickCount = 0;

        //FIXME: other game logic can be reset here!
    }

    public static void returnToMainMenu() {
        isReturningToMainMenu = true;
        timeStartedReturning = System.currentTimeMillis();

        clearGameData();

        // Open the Main Menu
        SwingUtilities.invokeLater(() -> {
            isReturningToMainMenu = false;
            Main.mainMenu.showCurrentMenu();
            Main.mainMenuIsActive = true;
        });
    }
}
