package lanse.template;

import lanse.template.screens.MainMenu;
import lanse.template.tools.Settings;
import lanse.template.tools.lagtest.ThreadNames;

import javax.swing.*;
import java.text.MessageFormat;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CentralInitializer {

    public static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    public static void initializeGame(){
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> Logger.getGlobal().log(Level.SEVERE, MessageFormat.format("UnhandledExceptionInThread", t.getName()), e));

        Settings.loadSettings();

        SwingUtilities.invokeLater(MainMenu::new);

        // Start server tick loop (10 times per second)
        scheduler.scheduleAtFixedRate(CentralTick::centralTick, 0, 100, TimeUnit.MILLISECONDS);

        Returner.clearGameData();

        ThreadNames.init();
    }
}
