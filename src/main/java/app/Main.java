package app;

import java.nio.file.Path;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import use_case.AccountStorageException;
import view.FontScaleManager;

public class Main {
    public static void main(String[] args) {
        FontScaleManager.configureNativeMenuBar("Personal Paper Library");
        SwingUtilities.invokeLater(() -> {
            FontScaleManager.installSystemLookAndFeel();
            try {
                final AccountAppBuilder login = TeamIntegrationMain.createWorkspace(Path.of("data"));
                final JFrame application = new JFrame("Personal Paper Library");
                application.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                login.attachMenuBar(application);
                application.setContentPane(login.buildPanel());
                application.setSize(1000, 650);
                application.setLocationRelativeTo(null);
                application.setVisible(true);
            } catch (AccountStorageException error) {
                JOptionPane.showMessageDialog(null, "Could not open the local account file.");
            }
        });
    }

    // Login supplies a builder for this account. The team’s workspace is assembled here.
    static JTabbedPane buildWorkspace(AppBuilder builder) {
        return builder
                .addSearchPaperView()
                .addPdfManagementView()
                .addGeneManagementView()
                .addOrganizePaperView()
                .addViewSavedPapersView()
                .addOrganizePaperUseCase()
                .addViewSavedPapersUseCase()
                .addLibraryRemovalUseCase()
                .addLibraryOpenPdfUseCase()
                .buildPanel();
    }
}
