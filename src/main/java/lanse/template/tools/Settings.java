package lanse.template.tools;

import lanse.template.Storage;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Written by Lanse
 * <br><br>
 * This class is responsible for saving and loading the Settings of the game to the config directory. **/
public class Settings {

    private static final Path SETTINGS_PATH = Path.of(Storage.projectDirectories.configDir, "settings.json");

    private static boolean drawFPS;
    private static boolean outlineText;
    private static float volume;
    private static boolean fullscreen;

    public static void loadSettings() {
        if (Files.exists(SETTINGS_PATH)) {
            try (BufferedReader reader = new BufferedReader(new FileReader(SETTINGS_PATH.toFile()))) {

                StringBuilder jsonContent = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    jsonContent.append(line);
                }

                JSONObject json = new JSONObject(jsonContent.toString());
                volume = json.optFloat("volume", 1f);
                drawFPS = json.optBoolean("drawFPS", false);
                outlineText = json.optBoolean("outlineText", true);
                fullscreen = json.optBoolean("fullscreen", false);

            } catch (IOException e) {
                Logger.getGlobal().log(Level.WARNING, "SettingsLoadError", e);
                setDefaultSettings();
            }
        } else {
            setDefaultSettings();
        }
    }

    private static void setDefaultSettings() {
        volume = 1f;
        drawFPS = false;
        outlineText = true;
        fullscreen = false;
        saveSettings();
    }

    public static void saveSettings() {
        try {
            Files.createDirectories(SETTINGS_PATH.getParent());

            JSONObject settingsJson = new JSONObject();
            settingsJson.put("volume", volume);
            settingsJson.put("drawFPS", drawFPS);
            settingsJson.put("fullscreen", fullscreen);
            settingsJson.put("outlineText", outlineText);
            //FIXME: Other settings can go here!

            try (FileWriter file = new FileWriter(SETTINGS_PATH.toFile())) {
                file.write(settingsJson.toString(4));
            }

        } catch (IOException e) {
            Logger.getGlobal().log(Level.WARNING, "SettingsSaveError", e);
        }
    }

    public static float getVolume() {
        return volume;
    }

    public static boolean shouldDrawFPS() {
        return drawFPS;
    }

    public static boolean outlineText() {
        return outlineText;
    }

    public static boolean isFullscreen() {
        return fullscreen;
    }

    public static void setOutlineText(boolean value) {
        outlineText = value;
    }

    public static void setShouldDrawFPS(boolean shouldDrawFPS) {
        drawFPS = shouldDrawFPS;
    }

    public static void setVolume(float volume) {
        Settings.volume = volume;
    }

    public static void shouldFullscreen(boolean shouldFullscreen) {
        fullscreen = shouldFullscreen;
    }
}