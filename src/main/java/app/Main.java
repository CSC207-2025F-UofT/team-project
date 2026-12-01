package app;

import view.FontScaleManager;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        FontScaleManager.configureNativeMenuBar("Personal Paper Library");

        SwingUtilities.invokeLater(() -> {
            FontScaleManager.installSystemLookAndFeel();
            final JFrame application = new AppBuilder("demo-user")
                    .addSearchPaperView()
                    .addPdfManagementView()
                    .addGeneManagementView()
                    .addOrganizePaperView()
                    .addViewSavedPapersView()
                    .addOrganizePaperUseCase()
                    .addViewSavedPapersUseCase()
                    .addLibraryRemovalUseCase()
                    .addLibraryOpenPdfUseCase()
                    .build();
            application.setSize(1000, 650);
            application.setLocationRelativeTo(null);
            application.setVisible(true);
        });
    }
}
