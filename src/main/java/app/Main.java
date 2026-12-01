package app;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            final JFrame application = new AppBuilder("demo-user")
                    .addSavePaperView()
                    .addRemovePaperView()
                    .addSavePaperUseCase()
                    .addRemovePaperUseCase()
                    .addPdfManagementView()
                    .build();
            application.setSize(560, 300);
            application.setLocationRelativeTo(null);
            application.setVisible(true);
        });
    }
}
