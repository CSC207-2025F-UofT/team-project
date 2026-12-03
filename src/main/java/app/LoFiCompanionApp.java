package app;

import data_access.CompanionFileStore;
import data_access.FocusSessionFileRepository;
import data_access.TaskFileStore;
import data_access.weather.PropertiesWeatherCityStore;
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
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import use_case.companion.CompanionService;
import use_case.focus.FocusSessionRepository;
import use_case.focus.FocusTimerService;
import use_case.task.TaskService;
import view.CompanionPanel;
import view.FocusHudPanel;
import view.WelcomeSetup;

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
        WelcomeSetup[] welcome = new WelcomeSetup[1];
        JLabel[] settingsFeedback = new JLabel[1];
        CompanionController companion = new CompanionController(data.companion, new CompanionPresenter(model -> {
            scene.display(model);
            if (settingsFeedback[0] != null) {
                settingsFeedback[0].setText(model.message);
            }
        }));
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
        JButton tasksButton = new JButton("Tasks");
        tasksButton.setName("open-tasks");
        tasksButton.addActionListener(event -> JOptionPane.showMessageDialog(frame, tasks.panel(),
                "Tasks", JOptionPane.PLAIN_MESSAGE));
        JButton settingsButton = new JButton("Settings");
        settingsButton.setName("open-settings");
        settingsButton.addActionListener(event -> {
            JPanel settings = new JPanel(new BorderLayout(8, 8));
            JPanel nameSettings = new JPanel();
            JTextField userName = new JTextField(16);
            userName.getAccessibleContext().setAccessibleName("Your name");
            JButton saveName = new JButton("Save your name");
            saveName.addActionListener(action -> companion.setUserName(userName.getText()));
            JLabel nameLabel = new JLabel("Your name");
            nameLabel.setLabelFor(userName);
            nameSettings.add(nameLabel);
            nameSettings.add(userName);
            nameSettings.add(saveName);
            settingsFeedback[0] = new JLabel(" ");
            settings.add(nameSettings, BorderLayout.NORTH);
            settings.add(weather.getPanel(), BorderLayout.CENTER);
            settings.add(settingsFeedback[0], BorderLayout.SOUTH);
            JOptionPane.showMessageDialog(frame, settings, "Settings", JOptionPane.PLAIN_MESSAGE);
            settingsFeedback[0] = null;
        });
        scene.setBottomActions(tasksButton, settingsButton);
        JPanel content = new JPanel(new BorderLayout());
        content.add(scene, BorderLayout.CENTER);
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
        boolean needsName = data.companion.getState().getUserName() == null && !data.companionUnavailable;
        if (needsName || data.needsCity) {
            JDialog dialog = new JDialog(frame, "Welcome", true);
            dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
            welcome[0] = new WelcomeSetup(data.companion.getState().getUserName(), data.hasCity,
                    companion, weather.getController(), weather.getModel(), weather.getPanel(), () -> {
                        welcome[0].close();
                        dialog.dispose();
                        welcome[0] = null;
                    });
            dialog.setContentPane(welcome[0]);
            dialog.setSize(1100, 700);
            dialog.setMinimumSize(new Dimension(760, 600));
            dialog.setLocationRelativeTo(frame);
            SwingUtilities.invokeLater(() -> dialog.setVisible(true));
        }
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
        private boolean companionUnavailable;
        private boolean needsCity;
        private boolean hasCity;
        private FocusSessionRepository focusStore;
        private List<FocusSession> history = List.of();

        InitialData(Path directory) {
            companion = loadCompanion(directory.resolve("companion.properties"));
            tasks = loadTasks(directory.resolve("tasks.json"));
            try {
                hasCity = new PropertiesWeatherCityStore(directory.resolve("weather-city.properties"))
                        .load().isPresent();
                needsCity = !hasCity;
            } catch (IOException | SecurityException failure) {
                warnings.add("Saved city could not be read; use Settings to review it.");
            }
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
                companionUnavailable = true;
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
