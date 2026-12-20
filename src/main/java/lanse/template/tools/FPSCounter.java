package lanse.template.tools;

public class FPSCounter {

    private static double fps = 0;
    private static long lastFrame = System.nanoTime();

    public static int FRAMES_PER_SECCOND = 30;

    private static double tps = 0;
    private static long lastTick = System.nanoTime();

    public static void frameRendered() {
        long now = System.nanoTime();

        //this was smoothed because the perfect tracker was annoyingly jumpy sometimes
        double currentFPS = 1_000_000_000.0 / (now - lastFrame);
        fps = fps * 0.9 + currentFPS * 0.1;
        lastFrame = now;
    }

    public static void ticked() {
        long now = System.nanoTime();

        //this was smoothed because the perfect tracker was annoyingly jumpy sometimes
        double currentTPS = 1_000_000_000.0 / (now - lastTick);
        tps = tps * 0.9 + currentTPS * 0.1;
        lastTick = now;
    }

    public static int getFPS() {
        return (int) Math.round(fps);
    }

    public static int getTPS() {
        return (int) Math.round(tps);
    }
}