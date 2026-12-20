package lanse.template.tools;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Written by Lanse and James
 * <br><br>
 * This class stores most textures in a map that can be efficiently searched. If a texture is missing, it automatically
 * sets it to the missing texture. **/
public class TextureKey {

    private static final Map<String, BufferedImage> TEXTURE_KEY = new HashMap<>();

    public static BufferedImage getTexture(String path) {
        BufferedImage cached = TEXTURE_KEY.get(path);
        if (cached != null) {
            return cached;
        }

        try {
            BufferedImage texture = ImageIO.read(Objects.requireNonNull(TextureKey.class.getClassLoader().getResourceAsStream(path)));
            TEXTURE_KEY.put(path, texture);
            return texture;
        }
        catch (IOException | NullPointerException e) {
            if (path.equals("invalid.png")) {
                Logger.getGlobal().log(Level.SEVERE, "Failed to load fallback texture: things are really broken!", e);
                throw new RuntimeException(e);
            }

            Logger.getGlobal().log(Level.WARNING, "Failed to load texture: " + path, e);
            BufferedImage invalid = invalidTexture();
            TEXTURE_KEY.put(path, invalid);
            return invalid;
        }
    }

    public static BufferedImage getCopyOfTexture(String path) {
        BufferedImage src = getTexture(path);
        BufferedImage copy = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        copy.getGraphics().drawImage(src, 0, 0, null);
        return copy;
    }

    public static BufferedImage invalidTexture() {
        return getTexture("invalid.png");
    }
}