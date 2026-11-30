package app;

import data_access.CompanionFileStore;
import data_access.FocusSessionFileRepository;
import interface_adapter.companion.CompanionController;
import interface_adapter.companion.CompanionPresenter;
import java.awt.BorderLayout;
import java.nio.file.Path;
import java.util.concurrent.ThreadLocalRandom;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;
import use_case.companion.CompanionService;
import use_case.focus.FocusTimerService;
import view.CompanionPanel;
import view.FocusTimerPanel;

/** Standalone integration demo with an accelerated clock and isolated demo data. */
public final class FocusLunaDemo {
    private FocusLunaDemo() {
    }

    public static void main(String[] args) {
        Path directory = Path.of(System.getProperty("user.home"), ".lofi-focus-luna-demo");
        Thread loader = new Thread(() -> {
            try {
                CompanionService companion = new CompanionService(
                        new CompanionFileStore(directory.resolve("companion.properties")),
                        bound -> ThreadLocalRandom.current().nextInt(bound));
                FocusSessionFileRepository repository =
                        new FocusSessionFileRepository(directory.resolve("focus_sessions.txt"));
                SwingUtilities.invokeLater(() -> show(companion, repository));
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                        "Could not load demo data: " + e.getMessage(),
                        "Storage Error", JOptionPane.ERROR_MESSAGE));
            }
        }, "focus-luna-loader");
        loader.start();
    }

    private static void show(CompanionService companion, FocusSessionFileRepository repository) {
        CompanionPanel companionPanel = new CompanionPanel();
        CompanionController controller = new CompanionController(companion,
                new CompanionPresenter(companionPanel::display));
        companionPanel.setController(controller);
        try {
            FocusTimerService timer = new FocusTimerService(repository,
                    session -> controller.completedSession(session.getId()));
            timer.setDuration(1);
            FocusTimerPanel timerPanel = new FocusTimerPanel(timer, 50);
            JPanel focusArea = new JPanel(new BorderLayout());
            focusArea.add(new JLabel("Demo clock: 1 focus minute takes about 3 seconds",
                    JLabel.CENTER), BorderLayout.NORTH);
            focusArea.add(timerPanel, BorderLayout.CENTER);
            JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, focusArea, companionPanel);
            split.setResizeWeight(0.32);
            JFrame frame = new JFrame("Focus and Luna — accelerated demo");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent event) {
                    timerPanel.stopTimer();
                    controller.close();
                }
            });
            frame.add(split);
            frame.setSize(1500, 760);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            controller.initialize();
        } catch (RuntimeException e) {
            controller.close();
            JOptionPane.showMessageDialog(null, "Could not load focus history: " + e.getMessage(),
                    "Storage Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
