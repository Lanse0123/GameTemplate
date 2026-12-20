package lanse.template.tools.lagtest;

/** Written by Lanse
 * <br><br>
 * This class is the center of all Multithreading in Bonk Universe. Each thread's name is tracked here, and can be added to
 * the Flame Graph Tester list to test for lag. **/
public class ThreadNames {

    public static String MAIN = "";
    public static final String DRAWING = "AWT-EventQueue-0";
    public static final String CENTRAL_TICK = "pool-1-thread-1";

    public static final String FLAME_GRAPH = "FlameSampler"; //dont put in the flame graph init, just here for centrality

    public static void init(){
        FlameGraphLagTester.INCLUDED_THREADS.add(CENTRAL_TICK);
        FlameGraphLagTester.INCLUDED_THREADS.add(DRAWING);
    }
}
