package app;
import data_access.FocusSessionFileRepository;
import use_case.focus.FocusSessionRepository;
import use_case.focus.FocusTimerService;
import view.FocusTimerPanel;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FocusTimerDemo {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            Path filePath = Paths.get(
                    System.getProperty("user.home"),
                    ".lofi-companion",
                    "focus_sessions.txt");

            FocusSessionRepository repository =
                    new FocusSessionFileRepository(filePath);

            try {
                FocusTimerService service =
                        new FocusTimerService(repository);

                JFrame frame = new JFrame("Lo-Fi Companion - Focus Timer");

                frame.setContentPane(new FocusTimerPanel(service));

                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

                frame.setSize(550, 550);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);

            } catch (IllegalStateException e) {

                JOptionPane.showMessageDialog(
                        null,
                        e.getMessage(),
                        "Storage Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
