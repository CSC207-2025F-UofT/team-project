package app;

import data_access.CompanionFileStore;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import view.CompanionPanel;
import view.FocusHudPanel;
import view.MusicDock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Explicit desktop smoke test: opens the production JFrame with a disposable user home. */
class WeatherStudyRoomIT {
    @TempDir
    private Path home;

    @Test
    void sharedWindowChangesWeatherAndRestoresSavedCityAfterReopen() throws Exception {
        assertFalse(GraphicsEnvironment.isHeadless(), "A desktop is required");
        String originalHome = System.getProperty("user.home");
        System.setProperty("user.home", home.toString());
        try {
            LoFiCompanionApp.main(new String[0]);
            JFrame first = waitFor(WeatherStudyRoomIT::findFrame);
            waitFor(() -> find(first, MusicDock.class, null));
            JDialog welcome = waitFor(() -> findDialog("Welcome"));
            waitFor(() -> status(welcome).startsWith("Search for a city") ? Boolean.TRUE : null);
            onEdt(() -> {
                find(welcome, JTextField.class, "welcome-name").setText("Test user");
                find(welcome, JButton.class, "welcome-save-name").doClick(0);
                return null;
            });
            waitFor(() -> {
                Path saved = home.resolve(".lofi-companion/companion.properties");
                return Files.exists(saved) && "Test user".equals(new CompanionFileStore(saved).load().getUserName())
                        ? Boolean.TRUE : null;
            });
            int defaultBackdrop = onEdt(() -> outdoorPixel(first));
            onEdt(() -> {
                JTextField input = find(welcome, JTextField.class, "weather-city");
                input.setText("Toronto");
                input.postActionEvent();
                return null;
            });
            waitFor(() -> status(welcome).startsWith("Choose a result") ? Boolean.TRUE : null);
            onEdt(() -> {
                JComboBox<?> matches = find(welcome, JComboBox.class, "weather-choices");
                boolean found = false;
                for (int index = 0; index < matches.getItemCount(); index++) {
                    if (matches.getItemAt(index).toString().contains("Toronto, Ontario, Canada")) {
                        matches.setSelectedIndex(index);
                        found = true;
                        break;
                    }
                }
                assertTrue(found, "Toronto, Ontario should appear as a selectable result");
                find(welcome, JButton.class, "weather-apply").doClick(0);
                return null;
            });
            String liveStatus = waitFor(() -> status(welcome).startsWith("Toronto, Ontario, Canada —")
                    ? status(welcome) : null);
            assertTrue(Files.isRegularFile(home.resolve(".lofi-companion/weather-city.properties")));
            waitFor(() -> find(welcome, JButton.class, "welcome-continue").isEnabled() ? Boolean.TRUE : null);
            onEdt(() -> {
                find(welcome, JButton.class, "welcome-continue").doClick(0);
                return null;
            });
            JDialog settings = openSettings(first);
            onEdt(() -> {
                assertTrue(liveStatus.contains("Unknown conditions") || liveStatus.contains("Cloudy")
                        || liveStatus.contains("Fog") || defaultBackdrop != outdoorPixel(first),
                        "A known weather condition should change the real scene");
                capture(first);
                find(settings, JTextField.class, "weather-city").setText(" ");
                find(settings, JButton.class, "weather-search").doClick(0);
                return null;
            });
            waitFor(() -> status(settings).startsWith("Enter a city") ? Boolean.TRUE : null);
            onEdt(() -> {
                assertEquals(defaultBackdrop, outdoorPixel(first), "Invalid city should repaint the default scene");
                settings.dispose();
                FocusHudPanel focus = find(first, FocusHudPanel.class, null);
                MusicDock music = find(first, MusicDock.class, null);
                assertNotNull(focus);
                assertNotNull(music);
                buttonWithText(focus, "Start").doClick(0);
                assertTrue(buttonWithText(focus, "Pause").isEnabled(), "Weather error must not block focus");
                buttonWithText(focus, "Reset").doClick(0);
                assertTrue(buttonWithText(music, "Play").isEnabled(), "Weather error must not disable music");
                first.dispose();
                return null;
            });

            LoFiCompanionApp.main(new String[0]);
            JFrame reopened = waitFor(WeatherStudyRoomIT::findFrame);
            JDialog reopenedSettings = openSettings(reopened);
            waitFor(() -> status(reopenedSettings).startsWith("Toronto, Ontario, Canada —")
                    ? Boolean.TRUE : null);
            System.out.println("SWING_WEATHER_OK: Toronto, Ontario; fallback/default pixels;"
                    + " focus start and music control availability; selected city restored after reopen");
        } finally {
            onEdt(() -> {
                for (Window window : Window.getWindows()) {
                    if (window.isDisplayable()) {
                        window.dispose();
                    }
                }
                return null;
            });
            System.setProperty("user.home", originalHome);
        }
    }

    private static int outdoorPixel(JFrame frame) {
        CompanionPanel room = find(frame, CompanionPanel.class, null);
        BufferedImage canvas = new BufferedImage(room.getWidth(), room.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = canvas.createGraphics();
        try {
            room.printAll(graphics);
            return canvas.getRGB(room.getWidth() * 64 / 100, room.getHeight() * 17 / 100);
        } finally {
            graphics.dispose();
        }
    }

    private static JButton buttonWithText(Container root, String text) {
        for (Component component : root.getComponents()) {
            if (component instanceof JButton && text.equals(((JButton) component).getText())) {
                return (JButton) component;
            }
            if (component instanceof Container) {
                JButton result = buttonWithText((Container) component, text);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    private static void capture(JFrame frame) throws Exception {
        Container content = frame.getContentPane();
        BufferedImage preview = new BufferedImage(content.getWidth(), content.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = preview.createGraphics();
        try {
            content.printAll(graphics);
        } finally {
            graphics.dispose();
        }
        ImageIO.write(preview, "png", Path.of("target", "weather-gui.png").toFile());
    }

    private static JFrame findFrame() {
        for (Window window : Window.getWindows()) {
            if (window.isShowing() && window instanceof JFrame
                    && "Lo-Fi Companion".equals(((JFrame) window).getTitle())) {
                return (JFrame) window;
            }
        }
        return null;
    }

    private static void checkErrorDialog() {
        for (Window window : Window.getWindows()) {
            if (window.isShowing() && window instanceof JDialog) {
                JDialog dialog = (JDialog) window;
                if ("Startup error".equals(dialog.getTitle())) {
                    JOptionPane pane = find(dialog, JOptionPane.class, null);
                    throw new AssertionError(pane == null ? "Startup error" : pane.getMessage());
                }
            }
        }
    }

    private static JDialog findDialog(String title) {
        for (Window window : Window.getWindows()) {
            if (window instanceof JDialog && window.isShowing()
                    && title.equals(((JDialog) window).getTitle())) {
                return (JDialog) window;
            }
        }
        return null;
    }

    private static JDialog openSettings(JFrame frame) throws Exception {
        SwingUtilities.invokeLater(() -> find(frame, JButton.class, "open-settings").doClick(0));
        return waitFor(() -> findDialog("Settings"));
    }

    private static String status(Component root) {
        JLabel label = find(root, JLabel.class, "weather-status");
        return label == null ? "" : label.getText();
    }

    private static <T> T waitFor(Callable<T> check) throws Exception {
        long deadline = System.nanoTime() + java.time.Duration.ofSeconds(18).toNanos();
        while (System.nanoTime() < deadline) {
            T result = onEdt(() -> {
                checkErrorDialog();
                return check.call();
            });
            if (result != null) {
                return result;
            }
            Thread.sleep(80);
        }
        throw new AssertionError("Timed out waiting for shared-window weather state");
    }

    private static <T> T onEdt(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        SwingUtilities.invokeAndWait(task);
        return task.get();
    }

    private static <T extends Component> T find(Component component, Class<T> type, String name) {
        if (type.isInstance(component) && (name == null || name.equals(component.getName()))) {
            return type.cast(component);
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                T nested = find(child, type, name);
                if (nested != null) {
                    return nested;
                }
            }
        }
        return null;
    }
}
