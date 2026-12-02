package app;

import data_access.FileUserDataAccessObject;
import data_access.InMemoryPaperLibraryDataAccess;
import data_access.FilePaperLibraryDataAccess;
import data_access.FilePdfLibraryDataAccess;
import data_access.PdfLibraryDataAccess;
import data_access.Pbkdf2PasswordService;
import entity.PaperLibrary;
import use_case.AccountStorageException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.nio.file.Path;

/** Starts the login screen and opens the current account's gene, graph and paper tabs. */
public final class TeamIntegrationMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                createWorkspace(Path.of("data")).build().setVisible(true);
            } catch (AccountStorageException error) {
                JOptionPane.showMessageDialog(null, "Could not open the local account file.");
            }
        });
    }

    static AccountAppBuilder createWorkspace(Path directory) {
        FileUserDataAccessObject users = new FileUserDataAccessObject(directory.resolve("accounts.properties"));
        // Saved papers are kept in data/papers, so they are still there after the app closes.
        GeneWorkspace workspace = createGeneWorkspace(directory, new FilePaperLibraryDataAccess(directory.resolve("papers")));
        return new AccountAppBuilder(users, new Pbkdf2PasswordService(), workspace, workspace::sessionChanged);
    }

    static GeneWorkspace createGeneWorkspace(Path directory, InMemoryPaperLibraryDataAccess papers) {
        // PDFs are copied into data/pdfs and kept after the app closes.
        return createGeneWorkspace(directory, papers, new FilePdfLibraryDataAccess(directory.resolve("pdfs"), papers));
    }

    static GeneWorkspace createGeneWorkspace(Path directory, InMemoryPaperLibraryDataAccess papers,
                                             PdfLibraryDataAccess pdfs) {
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