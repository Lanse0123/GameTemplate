package lanse.template;

import lanse.template.screens.GamePanel;
import lanse.template.screens.MainMenu;

public class Main {

    public static GamePanel gamePanel = null;
    public static MainMenu mainMenu;
    public static boolean mainMenuIsActive = false;

    public static void main(String[] args){
        CentralInitializer.initializeGame();
    }
}
