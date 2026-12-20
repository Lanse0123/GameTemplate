package lanse.template.tools;

import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Written by Lanse, taken from World War Chess
 * <br><br>
 * This class is responsible for playing the sounds. It is unused because we don't have enough sounds yet. **/
public class SoundManager {

    // Prevents audio spam from multiple NPCs
    public static boolean soundLimitReached = false;

    private static final Random random = new Random();

    public static void playSound(String key) {
        if (soundLimitReached || Settings.getVolume() <= 0) return;

        Clip clip = AudioKey.getClip("/sounds/" + key + ".ogg");
        if (clip == null) {
            Logger.getGlobal().log(Level.WARNING, "Sound not found: " + key);
            return;
        }

        playClip(clip);
    }

    public static void playSoundWithRandomPitch(String key) {
        if (soundLimitReached) return;

        byte[] audio = AudioKey.getSound("/sounds/" + key + ".ogg");
        if (audio == null) {
            Logger.getGlobal().log(Level.WARNING, "Sound not found: " + key);
            return;
        }

        try (AudioInputStream original = AudioSystem.getAudioInputStream(new ByteArrayInputStream(audio))) {
            AudioFormat format = original.getFormat();

            // Random pitch multiplier: 0.25x - 2.25x (TODO - TEST THIS AND ADJUST THIS IF BAD)
            float pitch = 0.25f + random.nextFloat() * 2.0f;

            AudioFormat newFormat = new AudioFormat(
                    format.getEncoding(),
                    format.getSampleRate() * pitch,
                    format.getSampleSizeInBits(),
                    format.getChannels(),
                    format.getFrameSize(),
                    format.getFrameRate() * pitch,
                    format.isBigEndian()
            );

            try (AudioInputStream pitchedStream = AudioSystem.getAudioInputStream(newFormat, original)) {
                Clip clip = AudioSystem.getClip();
                clip.open(pitchedStream);
                playClip(clip);
            }

        } catch (Exception e) {
            Logger.getGlobal().log(Level.WARNING, "Failed to play pitched sound: " + key, e);
        }
    }

    private static void playClip(Clip clip) {
        setVolume(clip, Settings.getVolume());

        clip.addLineListener(event -> {
            if (event.getType() == LineEvent.Type.STOP) {
                if (!clip.isRunning()) {
                    clip.close();
                }
            }
        });

        clip.start();
        soundLimitReached = true;
    }

    private static void setVolume(Clip clip, float volumePercentage) {
        try {
            FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);

            float volume = Math.clamp(volumePercentage, 0f, 1f);
            float min = gainControl.getMinimum();
            float max = gainControl.getMaximum();
            float gain = volume == 0f ? min : (float) (20.0 * Math.log10(volume));

            gainControl.setValue(Math.clamp(gain, min, max));

        } catch (Exception ignored) {}
    }
}