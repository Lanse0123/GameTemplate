package lanse.template.screens;

import lanse.template.tools.Settings;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Written by Lanse
 * <br><br>
 * This class is responsible for showing the data gathered from the Settings class. It also gives the user the options
 * to change the data of the Settings. **/
public class SettingsMenu extends JComponent {

    private final List<ToggleOption> options = new ArrayList<>();
    private final List<SliderOption> sliders = new ArrayList<>();
    private SliderOption currentlyDraggedSlider = null;

    private final Rectangle backButton = new Rectangle();
    protected final Runnable onClosedCallback;

    private static final int WIDTH = 400;
    private static final int HEIGHT = 50;
    private static final int SPACING = 20;

    public SettingsMenu(Runnable onClosedCallback) {
        this.onClosedCallback = onClosedCallback;

        options.add(new ToggleOption("Outline Text", Settings::outlineText, Settings::setOutlineText));
        sliders.add(new SliderOption("Volume", Settings::getVolume, Settings::setVolume));
        //FIXME: Add more options here!


        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleClick(e.getX(), e.getY());
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                handleMouseUp(e.getX(), e.getY());
                repaint();
            }
        });

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                handleDrag(e.getX(), e.getY());
                repaint();
            }
        });
    }

    public boolean handleClick(int mouseX, int mouseY) {
        if (!isVisible()) return false;

        // Back button
        if (backButton.contains(mouseX, mouseY)) {
            closeMenu();
            return true;
        }

        // toggles
        for (ToggleOption opt : options) {
            if (opt.bounds.contains(mouseX, mouseY)) {
                boolean newValue = !opt.getter.get();
                opt.setter.accept(newValue);
                Settings.saveSettings();
                return true;
            }
        }

        // sliders
        for (SliderOption slider : sliders) {
            if (slider.bounds.contains(mouseX, mouseY)) {
                float percent = (mouseX - slider.sliderBounds.x) / (float) slider.sliderBounds.width;
                percent = Math.clamp(percent, 0, 1);

                slider.setter.accept(percent);
                currentlyDraggedSlider = slider;
                return true;
            }
        }

        setVisible(false);
        return true;
    }

    public boolean handleDrag(int mouseX, int mouseY) {
        if (!isVisible()) return false;

        if (currentlyDraggedSlider != null) {
            float percent = (mouseX - currentlyDraggedSlider.sliderBounds.x) / (float) currentlyDraggedSlider.sliderBounds.width;
            percent = Math.clamp(percent, 0, 1);

            currentlyDraggedSlider.setter.accept(percent);
        }
        return true;
    }

    public boolean handleMouseUp(int mouseX, int mouseY) {
        if (!isVisible()) return false;
        if (currentlyDraggedSlider != null) {
            Settings.saveSettings();
            currentlyDraggedSlider = null;
        }
        return true;
    }

    private void closeMenu() {
        setVisible(false);
        currentlyDraggedSlider = null;

        if (onClosedCallback != null) {
            onClosedCallback.run();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw((Graphics2D) g, getWidth(), getHeight());
    }

    public void draw(Graphics2D g2d, int width, int height) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2d.setColor(new Color(50, 50, 50, 200));
        g2d.fillRect(0, 0, width, height);

        int totalItems = options.size() + sliders.size() + 2; //2=languages+back
        int totalHeight = totalItems * HEIGHT + (totalItems - 1) * SPACING;
        int startY = (height - totalHeight) / 2;

        FontMetrics fm = g2d.getFontMetrics();

        int i = 0;

        for (ToggleOption opt : options) {
            int x = (width - WIDTH) / 2;
            int y = startY + i * (HEIGHT + SPACING);

            g2d.setColor(new Color(58, 58, 58));
            g2d.fillRoundRect(x, y, WIDTH, HEIGHT, 12, 12);

            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRoundRect(x, y, WIDTH, HEIGHT, 12, 12);

            g2d.setColor(Color.WHITE);
            g2d.drawString(opt.label, x + 15, y + HEIGHT / 2 + fm.getAscent() / 2 - 2);

            String value = opt.getter.get() ? "On" : "Off";
            int valueWidth = fm.stringWidth(value);
            g2d.drawString(value, x + WIDTH - valueWidth - 15, y + HEIGHT / 2 + fm.getAscent() / 2 - 2);

            opt.bounds.setBounds(x, y, WIDTH, HEIGHT);

            i++;
        }

        for (SliderOption slider : sliders) {
            int x = (width - WIDTH) / 2;
            int y = startY + i * (HEIGHT + SPACING);

            g2d.setColor(new Color(58, 58, 58));
            g2d.fillRoundRect(x, y, WIDTH, HEIGHT, 12, 12);

            g2d.setColor(Color.BLACK);
            g2d.drawRoundRect(x, y, WIDTH, HEIGHT, 12, 12);

            g2d.setColor(Color.WHITE);
            g2d.drawString(slider.label, x + 15, y + HEIGHT / 2 + fm.getAscent() / 2 - 2);

            // slider bar
            int barX = x + 120;
            int barY = y + HEIGHT / 2 - 6;
            int barWidth = WIDTH - 160;
            int barHeight = 12;

            g2d.setColor(Color.DARK_GRAY);
            g2d.fillRoundRect(barX, barY, barWidth, barHeight, 6, 6);

            float percent = slider.getter.get();
            int fillWidth = (int) (barWidth * percent);

            g2d.setColor(new Color(100, 180, 255));
            g2d.fillRoundRect(barX, barY, fillWidth, barHeight, 6, 6);

            String text = Math.round(percent * 100) + "%";
            int textWidth = fm.stringWidth(text);
            g2d.setColor(Color.WHITE);
            g2d.drawString(text, x + WIDTH - textWidth - 15, y + HEIGHT / 2 + fm.getAscent() / 2 - 2);

            slider.sliderBounds.setBounds(barX, barY, barWidth, barHeight);
            slider.bounds.setBounds(x, y, WIDTH, HEIGHT);

            i++;
        }

        // Back button
        int backX = (width - WIDTH) / 2;
        int backY = startY + i * (HEIGHT + SPACING);

        g2d.setColor(new Color(58, 58, 58));
        g2d.fillRoundRect(backX, backY, WIDTH, HEIGHT, 12, 12);

        g2d.setColor(Color.BLACK);
        g2d.drawRoundRect(backX, backY, WIDTH, HEIGHT, 12, 12);

        String backText = "Back";
        int textWidth = fm.stringWidth(backText);

        g2d.setColor(Color.WHITE);
        g2d.drawString(backText, backX + (WIDTH - textWidth) / 2, backY + HEIGHT / 2 + fm.getAscent() / 2 - 2);

        backButton.setBounds(backX, backY, WIDTH, HEIGHT);
    }

    public abstract static class GenericOption<T> {
        public final String name;
        public String label;
        public final Supplier<T> getter;
        public final Consumer<T> setter;
        public final Rectangle bounds = new Rectangle();

        public GenericOption(String name, Supplier<T> getter, Consumer<T> setter) {
            this.name = name;
            this.label = name; // this used to be Translations.getTranslation(name);
            this.getter = getter;
            this.setter = setter;
        }
    }

    private static class ToggleOption extends GenericOption<Boolean> {
        ToggleOption(String name, Supplier<Boolean> getter, Consumer<Boolean> setter) {
            super(name, getter, setter);
        }
    }

    private static class SliderOption extends GenericOption<Float> {
        public final Rectangle sliderBounds = new Rectangle();
        SliderOption(String name, Supplier<Float> getter, Consumer<Float> setter) {
            super(name, getter, setter);
        }
    }
}