package app;

import data_access.FileCommentDataAccessObject;
import data_access.FileUserDataAccessObject;
import data_access.InMemoryPaperLibraryDataAccess;
import data_access.InMemoryPdfLibraryDataAccess;
import data_access.Pbkdf2PasswordService;
import entity.PaperLibrary;
import use_case.AccountStorageException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.nio.file.Path;
import java.util.function.Consumer;

/** Starts the login screen and opens the current account's gene, graph and paper tabs. */
public final class TeamIntegrationMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Path commentsFile = Path.of(System.getProperty("csc207.comments.file", "data/comments.json"));
                createWorkspace(Path.of("data"), commentsFile).build().setVisible(true);
            } catch (AccountStorageException error) {
                JOptionPane.showMessageDialog(null, "Could not open the local account file.");
            }
        });
    }

    static AccountAppBuilder createWorkspace(Path directory) {
        return createWorkspace(directory, directory.resolve("comments.json"));
    }

    private static AccountAppBuilder createWorkspace(Path directory, Path commentsFile) {
        FileUserDataAccessObject users = new FileUserDataAccessObject(directory.resolve("accounts.properties"));
        FileCommentDataAccessObject comments = new FileCommentDataAccessObject(commentsFile);
        InMemoryPaperLibraryDataAccess papers = new InMemoryPaperLibraryDataAccess();
        GeneWorkspace workspace = createGeneWorkspace(directory, papers, new InMemoryPdfLibraryDataAccess(papers),
                builder -> builder.addSearchPaperView(comments, users::getCurrentUsername));
        return new AccountAppBuilder(users, new Pbkdf2PasswordService(), workspace, workspace::sessionChanged);
    }

    static GeneWorkspace createGeneWorkspace(Path directory, InMemoryPaperLibraryDataAccess papers) {
        return createGeneWorkspace(directory, papers, new InMemoryPdfLibraryDataAccess(papers));
    }

    static GeneWorkspace createGeneWorkspace(Path directory, InMemoryPaperLibraryDataAccess papers,
                                             InMemoryPdfLibraryDataAccess pdfs) {
        return createGeneWorkspace(directory, papers, pdfs, AppBuilder::addSearchPaperView);
    }

    private static GeneWorkspace createGeneWorkspace(Path directory, InMemoryPaperLibraryDataAccess papers,
                                                     InMemoryPdfLibraryDataAccess pdfs, Consumer<AppBuilder> addSearch) {
        return new GeneWorkspace(directory, user -> geneId -> {
            PaperLibrary library = papers.loadLibrary(user);
            return library.getSavedUrls().stream().anyMatch(url -> library.getGeneTags(url).contains(geneId));
        }, (user, genes) -> {
            AppBuilder builder = new AppBuilder(user, papers, pdfs, genes);
            addSearch.accept(builder);
            return builder.addPdfManagementView()
                    .addOrganizePaperView().addOrganizePaperUseCase()
                    .addViewSavedPapersView().addViewSavedPapersUseCase()
                    .addLibraryRemovalUseCase().addLibraryOpenPdfUseCase()
                    .buildPanel();
        });
    }
}
