package app;

import data_access.CompanionFileStore;
import interface_adapter.companion.CompanionController;
import interface_adapter.companion.CompanionPresenter;
import use_case.companion.CompanionService;
import view.CompanionPanel;
import java.nio.file.Path;
import java.util.concurrent.ThreadLocalRandom;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class CompanionDemo {
    public static void main(String[] args) {
        Path file = Path.of(System.getProperty("user.home"), ".lofi-companion", "companion.properties");
        Thread loader = new Thread(() -> {
            try {
                CompanionService service = new CompanionService(new CompanionFileStore(file),
                        bound -> ThreadLocalRandom.current().nextInt(bound));
                SwingUtilities.invokeLater(() -> show(service));
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                        "Could not load companion data: " + e.getMessage(),
                        "Companion error", JOptionPane.ERROR_MESSAGE));
            }
        }, "companion-loader");
        loader.start();
    }

    private static void show(CompanionService service) {
        CompanionPanel panel = new CompanionPanel();
        CompanionController controller = new CompanionController(service, new CompanionPresenter(panel::display));
        panel.setController(controller);
        JFrame frame = new JFrame("Companion Demo");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent event) { controller.close(); }
        });
        frame.add(panel);
        frame.pack();
        frame.setMinimumSize(new java.awt.Dimension(720, 580));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        controller.initialize();
    }
}
