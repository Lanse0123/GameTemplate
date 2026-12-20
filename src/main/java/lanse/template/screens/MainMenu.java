package lanse.template.screens;

import lanse.template.Main;
import lanse.template.tools.Settings;
import lanse.template.StartGame;
import lanse.template.tools.FPSCounter;
import lanse.template.tools.utils.LogManager;
import lanse.template.tools.utils.OutlinedButton;
import lanse.template.tools.utils.Desktop;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/** Written by Lanse and James
 * <br><br>
 * This class is responsible for showing the Main Menu of the game, and all of the button logic for the screen. **/
public class MainMenu extends JFrame {

    private final CardLayout layout;
    private final JPanel root;

    // Button order (for tabbing)
    private List<JButton> buttonComponents;
    private final SettingsMenu settingsMenu;

    private static JButton toggleUIButton;
    private boolean uiIsVisible;

    public MainMenu() {
        super("Your Game's Name");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1824, 1025);
        setExtendedState(MAXIMIZED_BOTH);
        if (Settings.isFullscreen()) {
            setUndecorated(true);
            GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().setFullScreenWindow(this);
        }
        setLocationRelativeTo(null);

        layout = new CardLayout();
        root = new JPanel(layout);
        root.setBackground(Color.BLACK);

        createToggleUIButton();
        root.add(mainMenu(), "MAIN");

        setContentPane(root);

        settingsMenu = new SettingsMenu(() -> {
            setMainMenuVisible(true);
            buttonComponents.stream().filter((comp) -> comp.getName().equals("Settings")).findFirst().ifPresent(Component::requestFocus);
        });

        settingsMenu.setBounds(0, 0, getWidth(), getHeight());
        getLayeredPane().add(settingsMenu, JLayeredPane.MODAL_LAYER);
        settingsMenu.setVisible(false);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent e) {
                settingsMenu.setSize(getWidth(), getHeight());
            }
        });

        layout.show(root, "MAIN");

        setVisible(true);

        //TODO - make reloadable
        new Timer(1000 / FPSCounter.FRAMES_PER_SECCOND, _ -> {
            repaint();
            getGlassPane().repaint();
        }).start();

        Main.mainMenu = this;
        Main.mainMenuIsActive = true;
    }

    private JPanel mainMenu() {
        JPanel panel = basePanel();
        buttonComponents = List.of(
                menuButton(panel, "Play", this::startGame),
                menuButton(panel, "Settings", this::openSettings),
                menuButton(panel, "Quit", () -> System.exit(0)),
                toggleUIButton
        );

        return panel;
    }

    private JPanel basePanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
            }
        };

        panel.setOpaque(true);
        panel.setBackground(Color.BLACK);
        panel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.insets = new Insets(15, 0, 15, 0);
        panel.putClientProperty("constraints", gbc);

        return panel;
    }

    private JButton menuButton(JPanel panel, String text, Runnable action) {
        JButton button = new OutlinedButton(text);

        button.setName(text);

        int buttonWidth = 520;
        int buttonHeight = 80;

        button.setPreferredSize(new Dimension(buttonWidth, buttonHeight));
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setForeground(Color.LIGHT_GRAY);
        button.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                button.setFont(button.getFont().deriveFont((float)button.getFont().getSize() + 10));
                button.setForeground(Color.YELLOW);
            }

            @Override
            public void focusLost(FocusEvent e) {
                button.setFont(button.getFont().deriveFont((float)button.getFont().getSize() - 10));
                button.setForeground(Color.LIGHT_GRAY);
            }
        });

        button.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {}

            @Override
            public void mousePressed(MouseEvent e) {}

            @Override
            public void mouseReleased(MouseEvent e) {}

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setFont(button.getFont().deriveFont((float)button.getFont().getSize() + 10));
                button.setForeground(Color.YELLOW);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setFont(button.getFont().deriveFont((float)button.getFont().getSize() - 10));
                button.setForeground(Color.LIGHT_GRAY);
            }
        });

        Font font = fitFontToWidth(button, text, new Font("Arial", Font.BOLD, 42), buttonWidth - 40);
        button.setFont(font);

        button.addActionListener(_ -> action.run());

        GridBagConstraints gbc = (GridBagConstraints) panel.getClientProperty("constraints");

        panel.add(button, gbc);
        gbc.gridy++;
        return button;
    }

    private Font fitFontToWidth(JButton button, String text, Font baseFont, int maxWidth) {
        Font font = baseFont;
        FontMetrics fm = button.getFontMetrics(font);

        while (fm.stringWidth(text) > maxWidth && font.getSize() > 12) {
            font = font.deriveFont((float) (font.getSize() - 1));
            fm = button.getFontMetrics(font);
        }

        return font;
    }

    private void startGame() {
        setMainMenuVisible(false);
        StartGame.startGame(this);
    }

    private void openSettings() {
        setMainMenuVisible(false);
        settingsMenu.setVisible(true);
        settingsMenu.repaint();
    }

    private void openLogs() {
        Desktop.open(LogManager.getLogDir().toUri());
    }

    public void setMainMenuVisible(boolean visible) {
        for (Component comp : buttonComponents) {
            comp.setVisible(visible);
        }
    }

    private void createToggleUIButton() {
        int padding = 10;
        int bottom_padding = 40;

        toggleUIButton = new JButton("UI");
        toggleUIButton.setName("UI");
        toggleUIButton.setBounds(
                getWidth() - padding - toggleUIButton.getPreferredSize().width,
                getHeight() - bottom_padding - toggleUIButton.getPreferredSize().height,
                toggleUIButton.getPreferredSize().width, toggleUIButton.getPreferredSize().height
        );
        toggleUIButton.setFocusPainted(false);
        toggleUIButton.setBackground(new Color(255,255,255,180));
        toggleUIButton.addActionListener(_ -> toggleMenuButtons());

        getLayeredPane().add(toggleUIButton, JLayeredPane.DEFAULT_LAYER);

        uiIsVisible = true;

        // keep button in corner when window resizes
        addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                toggleUIButton.setBounds(
                        getWidth() - padding - toggleUIButton.getPreferredSize().width,
                        getHeight() - bottom_padding - toggleUIButton.getPreferredSize().height,
                        toggleUIButton.getPreferredSize().width, toggleUIButton.getPreferredSize().height
                );
            }
        });
    }

    private void toggleMenuButtons() {
        uiIsVisible = !uiIsVisible;
        if (buttonComponents != null) {
            for (Component comp : buttonComponents) {
                if (comp != toggleUIButton) {
                    comp.setVisible(uiIsVisible);
                }
            }
        }
    }

    private void restoreMenu() {
        uiIsVisible = true;
        if (buttonComponents != null) {
            for (Component comp : buttonComponents) {
                comp.setVisible(true);
            }
        }
    }

    private void hideMenu() {
        uiIsVisible = false;
        if (buttonComponents != null) {
            for (Component comp : buttonComponents) {
                comp.setVisible(false);
            }
        }
    }

    public static void hideToggleUIButton(){
        toggleUIButton.setVisible(false);
    }

    public static void showToggleUIButton(){
        toggleUIButton.setVisible(true);
    }

    public void showCurrentMenu() {
        setContentPane(root);
        root.setVisible(true);
        restoreMenu();
    }
}