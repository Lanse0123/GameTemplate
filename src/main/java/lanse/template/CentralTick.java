package lanse.template;

import lanse.template.screens.GamePanel;
import lanse.template.tools.FPSCounter;
import lanse.template.tools.SoundManager;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Written by Lanse and James
 * <br><br>
 * This is the class in which all game logic is ticked. This is the timer, the center, the core. This class's lag is measured
 * in the Flame Graph and Thread Names to make sure it is running properly, since so much is called from here. **/
public class CentralTick {

    public static int tickCount;
    public static boolean isGameActive = false;
    public static long previousTime = System.currentTimeMillis();

    public static boolean isFrozen = false;
    public static boolean shouldStep = false;
    public static final int MAX_TICK = 2147420696;
    public static final int DEFAULT_TICK_RATE = 60;

    public static void centralTick() {
        // This runs 10 times per second by default.

        SoundManager.soundLimitReached = false;

        GamePanel gamePanel = Main.gamePanel;
        if (!isGameActive || gamePanel == null || gamePanel.pauseMenu.isOpen()) return;

        try {
            if (isFrozen){
                if (shouldStep){
                    shouldStep = false;
                } else {
                    return;
                }
            }

            tickCount++;
            if (tickCount > MAX_TICK) tickCount = 0;
            previousTime = System.currentTimeMillis();

            FPSCounter.ticked();

            //FIXME: Other tick logic can go here!

        } catch (Exception e){
            Logger.getGlobal().log(Level.SEVERE, "Unknown error in Central Tick", e);
        }
    }

    public static double getDeltaTime() {
        long now = System.currentTimeMillis();
        return Math.clamp((now - previousTime) / tickLengthMillis, 0.0, 1.0);
    }

    public static final ScheduledExecutorService TICK_SCHEDULER = Executors.newScheduledThreadPool(1);
    private static ScheduledFuture<?> tickTask;
    private static int currentTickRate = 10;
    private static double tickLengthMillis = 100.0;

    public static synchronized void startTickLoop(int tickRate) {
        tickRate = Math.clamp(tickRate, 1, 500);

        currentTickRate = tickRate;
        tickLengthMillis = Math.round(1000.0 / tickRate);

        long periodMillis = Math.max(1, Math.round(1000.0 / tickRate));

        tickTask = TICK_SCHEDULER.scheduleWithFixedDelay(CentralTick::centralTick, 0, periodMillis, TimeUnit.MILLISECONDS);
    }

    public static synchronized void stopTickLoop() {
        if (tickTask != null) {
            tickTask.cancel(false);
            tickTask = null;
        }
    }

    public static synchronized void changeTickRateTo(int newTickRate) {
        stopTickLoop();
        startTickLoop(newTickRate);
    }

    public static void setTickCount(int newTickCount) {
        tickCount = newTickCount % MAX_TICK;
    }

    public static int getCurrentTickRate() {
        return currentTickRate;
    }

    public static double getTickLengthMillis() {
        return tickLengthMillis;
    }
}
