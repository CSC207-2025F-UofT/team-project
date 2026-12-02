package app;

import data_access.FileUserDataAccessObject;
import data_access.InMemoryPaperLibraryDataAccess;
import data_access.InMemoryPdfLibraryDataAccess;
import data_access.Pbkdf2PasswordService;
import entity.PaperLibrary;
import use_case.AccountStorageException;
import view.FontScaleManager;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.nio.file.Path;

/** Starts the login screen and opens the current account's gene, graph and paper tabs. */
public final class TeamIntegrationMain {
    public static void main(String[] args) {
        FontScaleManager.configureNativeMenuBar("Research Paper Manager");
        SwingUtilities.invokeLater(() -> {
            FontScaleManager.installSystemLookAndFeel();
            try {
                createWorkspace(Path.of("data")).build().setVisible(true);
            } catch (AccountStorageException error) {
                JOptionPane.showMessageDialog(null, "Could not open the local account file.");
            }
        });
    }

    static AccountAppBuilder createWorkspace(Path directory) {
        FileUserDataAccessObject users = new FileUserDataAccessObject(directory.resolve("accounts.properties"));
        GeneWorkspace workspace = createGeneWorkspace(directory, new InMemoryPaperLibraryDataAccess());
        return new AccountAppBuilder(users, new Pbkdf2PasswordService(), workspace, workspace::sessionChanged);
    }

    static GeneWorkspace createGeneWorkspace(Path directory, InMemoryPaperLibraryDataAccess papers) {
        return createGeneWorkspace(directory, papers, new InMemoryPdfLibraryDataAccess(papers));
    }

    static GeneWorkspace createGeneWorkspace(Path directory, InMemoryPaperLibraryDataAccess papers,
                                             InMemoryPdfLibraryDataAccess pdfs) {
        return new GeneWorkspace(directory, user -> geneId -> {
            PaperLibrary library = papers.loadLibrary(user);
            return library.getSavedUrls().stream().anyMatch(url -> library.getGeneTags(url).contains(geneId));
        }, (user, genes) -> new AppBuilder(user, papers, pdfs, genes)
                .addSearchPaperView()
                .addPdfManagementView()
                .addOrganizePaperView().addOrganizePaperUseCase()
                .addViewSavedPapersView().addViewSavedPapersUseCase()
                .addLibraryRemovalUseCase().addLibraryOpenPdfUseCase()
                .buildPanel());
    }
}
