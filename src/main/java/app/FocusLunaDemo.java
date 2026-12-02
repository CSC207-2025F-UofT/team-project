package app;

import data_access.CompanionFileStore;
import data_access.FocusSessionFileRepository;
import interface_adapter.companion.CompanionController;
import interface_adapter.companion.CompanionPresenter;
import java.nio.file.Path;
import java.util.concurrent.ThreadLocalRandom;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import use_case.companion.CompanionService;
import use_case.focus.FocusTimerService;
import view.CompanionPanel;
import view.FocusHudPanel;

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
            long clockStart = System.nanoTime();
            FocusTimerService timer = new FocusTimerService(repository,
                    session -> controller.completedSession(session.getId()),
                    () -> (System.nanoTime() - clockStart) * 20);
            timer.setDuration(1);
            companionPanel.setRewardRetryAction(() -> FocusRewards.recover(timer, controller, true));
            FocusHudPanel timerPanel = new FocusHudPanel(timer, 50);
            companionPanel.setFocusOverlay(timerPanel, timerPanel.getSessionsButton());
            JFrame frame = new JFrame("Focus and Luna — accelerated demo");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent event) {
                    timerPanel.stopTimer();
                    controller.close();
                }
            });
            frame.add(companionPanel);
            frame.setSize(1100, 700);
            frame.setMinimumSize(new java.awt.Dimension(900, 640));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            controller.initialize();
            FocusRewards.recover(timer, controller, false);
        } catch (RuntimeException e) {
            controller.close();
            JOptionPane.showMessageDialog(null, "Could not load focus history: " + e.getMessage(),
                    "Storage Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
