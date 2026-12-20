package lanse.template.tools.utils;

import java.net.URI;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Written by James
 * <br><br>
 * This is a helper class which opens a link in a new browser. **/
public class Desktop {

    public static void open(URI url) {
        try {
            if (java.awt.Desktop.isDesktopSupported() && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
                java.awt.Desktop.getDesktop().browse(url);
            } else {
                // fallback for some linux environments
                Runtime.getRuntime().exec(new String[] { "xdg-open", url.toString() });
            }
        } catch (Exception ex) {
            Logger.getGlobal().log(Level.WARNING, "Unable to open link: " + url, ex);
        }
    }
}
