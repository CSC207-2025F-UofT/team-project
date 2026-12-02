package app;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javax.sound.sampled.LineUnavailableException;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import view.CompanionPanel;
import view.FocusHudPanel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Opt-in real windows with disposable files and a deterministic audio-device failure. */
class StudyRoomHardeningIT {
    @TempDir
    private Path home;

    @Test
    void noAudioDoesNotBlockTheRoomAndTasksSurviveAReopen() throws Exception {
        JFrame first = openWithoutAudio();
        onSwing(() -> {
            assertNotNull(find(first, CompanionPanel.class, null));
            assertNotNull(find(first, FocusHudPanel.class, null));
            assertNotNull(find(first, JTextField.class, "weather-city"));
            find(first, JTabbedPane.class, null).setSelectedIndex(1);
            return null;
        });
        addTask(first, "Read CSC207");
        JCheckBox checkbox = waitFor(() -> find(first, JCheckBox.class, "task-completed"));
        onSwing(() -> {
            checkbox.doClick(0);
            return null;
        });
        waitFor(() -> {
            JCheckBox completed = find(first, JCheckBox.class, "task-completed");
            return completed != null && completed.isSelected() && completed.isEnabled() ? completed : null;
        });
        onSwing(() -> {
            first.dispose();
            return null;
        });

        JFrame reopened = openWithoutAudio();
        JCheckBox restored = waitFor(() -> find(reopened, JCheckBox.class, "task-completed"));
        onSwing(() -> {
            assertEquals("Read CSC207", restored.getText());
            assertTrue(restored.isSelected());
            return null;
        });
    }

    @Test
    void corruptLocalFilesAreKeptAndOtherControlsStillLoad() throws Exception {
        Path directory = Files.createDirectory(home.resolve(".lofi-companion"));
        Path tasks = directory.resolve("tasks.json");
        Path focus = directory.resolve("focus_sessions.txt");
        Path companion = directory.resolve("companion.properties");
        Files.writeString(tasks, "broken tasks");
        Files.writeString(focus, "broken focus history");
        Files.writeString(companion, "version=broken");
        JFrame frame = openWithoutAudio();
        onSwing(() -> {
            JPanel warnings = find(frame, JPanel.class, "startup-warnings");
            assertNotNull(warnings);
            assertEquals(3, warnings.getComponentCount());
            assertNotNull(find(frame, FocusHudPanel.class, null));
            return null;
        });
        addTask(frame, "Temporary task");
        waitFor(() -> find(frame, JCheckBox.class, "task-completed"));
        assertEquals("broken tasks", Files.readString(tasks));
        assertEquals("broken focus history", Files.readString(focus));
        assertEquals("version=broken", Files.readString(companion));
    }

    @AfterEach
    void closeWindows() throws Exception {
        onSwing(() -> {
            for (Window window : Window.getWindows()) {
                if (window.isDisplayable()) {
                    window.dispose();
                }
            }
            return null;
        });
    }

    private JFrame openWithoutAudio() throws Exception {
        assertFalse(GraphicsEnvironment.isHeadless(), "A desktop is required.");
        LoFiCompanionApp.launch(home, source -> {
            throw new LineUnavailableException("test audio device unavailable");
        });
        return waitFor(() -> {
            for (Window window : Window.getWindows()) {
                if (window instanceof JFrame && window.isShowing()
                        && "Lo-Fi Companion".equals(((JFrame) window).getTitle())
                        && find(window, JPanel.class, "music-unavailable") != null) {
                    return (JFrame) window;
                }
            }
            return null;
        });
    }

    private static void addTask(JFrame frame, String title) throws Exception {
        JButton add = waitFor(() -> {
            JButton button = find(frame, JButton.class, "task-add");
            return button != null && button.isEnabled() ? button : null;
        });
        onSwing(() -> {
            find(frame, JTextField.class, "task-input").setText(title);
            add.doClick(0);
            return null;
        });
    }

    private static <T> T waitFor(Callable<T> query) throws Exception {
        long limit = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (System.nanoTime() < limit) {
            T result = onSwing(query);
            if (result != null) {
                return result;
            }
            Thread.sleep(40);
        }
        throw new AssertionError("Timed out waiting for the study-room control.");
    }

    private static <T> T onSwing(Callable<T> query) throws Exception {
        FutureTask<T> task = new FutureTask<>(query);
        SwingUtilities.invokeAndWait(task);
        return task.get();
    }

    private static <T extends Component> T find(Component root, Class<T> kind, String name) {
        if (kind.isInstance(root) && (name == null || name.equals(root.getName()))) {
            return kind.cast(root);
        }
        if (root instanceof Container) {
            for (Component child : ((Container) root).getComponents()) {
                T result = find(child, kind, name);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }
}
