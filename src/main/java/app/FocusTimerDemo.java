package app;
import use_case.focus.FocusTimerService;
import view.FocusTimerPanel;
import javax.swing.*;

public class FocusTimerDemo {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            FocusTimerService service =
                    new FocusTimerService();

            JFrame frame = new JFrame(
                    "Lo-Fi Companion - Focus Timer");

            frame.setContentPane(
                    new FocusTimerPanel(service));

            frame.setDefaultCloseOperation(
                    JFrame.EXIT_ON_CLOSE);

            frame.setSize(550, 550);

            frame.setLocationRelativeTo(null);

            frame.setVisible(true);
        });
    }
}
