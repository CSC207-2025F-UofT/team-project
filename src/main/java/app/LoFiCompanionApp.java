package app;

import data_access.CompanionFileStore;
import data_access.FocusSessionFileRepository;
import data_access.TaskFileStore;
import entity.FocusSession;
import interface_adapter.companion.CompanionController;
import interface_adapter.companion.CompanionPresenter;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.IntUnaryOperator;
import java.util.function.LongSupplier;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import use_case.companion.CompanionService;
import use_case.focus.FocusSessionRepository;
import use_case.focus.FocusTimerService;
import use_case.task.TaskService;
import view.CompanionPanel;
import view.FocusHudPanel;

/** Shared Swing application; each device and local store can fail independently. */
public final class LoFiCompanionApp {
    private LoFiCompanionApp() {
    }

    public static FocusTimerService connectFocus(FocusSessionRepository repository, CompanionController controller) {
        return connectFocus(repository, controller, System::nanoTime);
    }

    static FocusTimerService connectFocus(FocusSessionRepository repository, CompanionController controller,
            LongSupplier clock) {
        return new FocusTimerService(repository, session -> controller.completedSession(session.getId()), clock);
    }

    public static void main(String[] args) {
        launch(Path.of(System.getProperty("user.home")), MusicAssembly::openAudio);
    }

    static void launch(Path home, MusicAssembly.AudioLoader audioLoader) {
        Thread loader = new Thread(() -> {
            InitialData data = new InitialData(home.resolve(".lofi-companion"));
            SwingUtilities.invokeLater(() -> show(home, data, audioLoader));
        }, "lofi-app-loader");
        loader.start();
    }

    private static void show(Path home, InitialData data, MusicAssembly.AudioLoader audioLoader) {
        CompanionPanel scene = new CompanionPanel();
        CompanionController companion = new CompanionController(data.companion, new CompanionPresenter(scene::display));
        scene.setController(companion);
        FocusTimerService focus = new FocusTimerService(data.focusStore, data.history,
                session -> companion.completedSession(session.getId()));
        scene.setRewardRetryAction(() -> FocusRewards.recover(focus, companion, true));
        FocusHudPanel hud = new FocusHudPanel(focus, 1000);
        scene.setFocusOverlay(hud, hud.getSessionsButton());

        TaskAssembly tasks = new TaskAssembly(data.tasks);
        MusicAssembly music = new MusicAssembly(home.resolve(".lofi-playlist.txt"),
                scene::setMusicOverlay, audioLoader, true);
        WeatherAssembly weather = new WeatherAssembly(home, scene);
        JPanel room = new JPanel(new BorderLayout());
        room.add(weather.getPanel(), BorderLayout.NORTH);
        room.add(scene, BorderLayout.CENTER);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Study room", room);
        tabs.addTab("Tasks", tasks.panel());

        JFrame frame = new JFrame("Lo-Fi Companion");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                if (focus.hasPendingSave()) {
                    int choice = JOptionPane.showConfirmDialog(frame,
                            "A completed focus session is not saved. Close and lose that session?",
                            "Unsaved focus session", JOptionPane.YES_NO_OPTION);
                    if (choice != JOptionPane.YES_OPTION) {
                        return;
                    }
                }
                frame.dispose();
            }

            @Override
            public void windowClosed(WindowEvent event) {
                hud.stopTimer();
                tasks.close();
                weather.close();
                music.close();
                companion.close();
            }
        });
        JPanel content = new JPanel(new BorderLayout());
        content.add(tabs, BorderLayout.CENTER);
        if (!data.warnings.isEmpty()) {
            content.add(warningsPanel(data.warnings), BorderLayout.SOUTH);
        }
        frame.setContentPane(content);
        frame.setSize(1100, 700);
        frame.setMinimumSize(new Dimension(900, 640));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        music.start();
        companion.initialize();
        FocusRewards.recover(focus, companion, false);
        weather.getPanel().restoreSavedCity();
        tasks.panel().load();
    }

    private static JPanel warningsPanel(List<String> messages) {
        JPanel warning = new JPanel();
        warning.setName("startup-warnings");
        warning.setLayout(new BoxLayout(warning, BoxLayout.Y_AXIS));
        warning.setBorder(BorderFactory.createEmptyBorder(4, 12, 5, 12));
        for (String text : messages) {
            warning.add(new JLabel(text));
        }
        return warning;
    }

    /** Local stores are read before showing Swing; an unreadable file is left untouched. */
    private static final class InitialData {
        private final List<String> warnings = new ArrayList<>();
        private final CompanionService companion;
        private final TaskService tasks;
        private FocusSessionRepository focusStore;
        private List<FocusSession> history = List.of();

        InitialData(Path directory) {
            companion = loadCompanion(directory.resolve("companion.properties"));
            tasks = loadTasks(directory.resolve("tasks.json"));
            FocusSessionRepository store = new FocusSessionFileRepository(directory.resolve("focus_sessions.txt"));
            try {
                history = store.loadSessions();
                focusStore = store;
            } catch (IllegalStateException | SecurityException failure) {
                warnings.add("Focus history could not be opened. New sessions are temporary; the file was kept.");
            }
        }

        private CompanionService loadCompanion(Path file) {
            IntUnaryOperator random = bound -> ThreadLocalRandom.current().nextInt(bound);
            try {
                return new CompanionService(new CompanionFileStore(file), random);
            } catch (IOException | IllegalArgumentException | SecurityException failure) {
                warnings.add("Luna's saved data could not be opened. Changes are disabled; the file was kept.");
                return CompanionService.readOnly(random);
            }
        }

        private TaskService loadTasks(Path file) {
            try {
                return new TaskService(new TaskFileStore(file));
            } catch (IOException | SecurityException failure) {
                warnings.add("Tasks could not be opened. Changes are temporary; the file was kept.");
                return new TaskService();
            }
        }
    }
}
