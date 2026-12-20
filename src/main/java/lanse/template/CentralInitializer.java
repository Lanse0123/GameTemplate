package lanse.template;

import lanse.template.screens.MainMenu;
import lanse.template.tools.Settings;
import lanse.template.tools.lagtest.ThreadNames;

import javax.swing.*;
import java.text.MessageFormat;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CentralInitializer {

    public static void initializeGame(){
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> Logger.getGlobal().log(Level.SEVERE, MessageFormat.format("UnhandledExceptionInThread", t.getName()), e));

        Settings.loadSettings();

        SwingUtilities.invokeLater(MainMenu::new);

        Returner.clearGameData();

        ThreadNames.init();
    }
}
