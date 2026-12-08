package app;

import data_access.FileCommentDataAccessObject;
import data_access.FilePaperLibraryDataAccess;
import data_access.FilePdfLibraryDataAccess;
import data_access.FileUserDataAccessObject;
import data_access.InMemoryPaperLibraryDataAccess;
import data_access.InMemoryPdfLibraryDataAccess;
import data_access.Pbkdf2PasswordService;
import data_access.PdfLibraryDataAccess;
import java.nio.file.Path;
import use_case.LibraryStorageException;

/**
 * Connects login and logout to the team's workspace.
 */
public final class TeamIntegrationMain {
    public static void main(String[] args) {
        Main.main(args);
    }

    /** @throws LibraryStorageException if data/papers or data/pdfs can't be used */
    static AccountAppBuilder createWorkspace(Path directory) {
        FileUserDataAccessObject users = new FileUserDataAccessObject(directory.resolve("accounts.properties"));
        // Saved papers (data/papers) and PDFs (data/pdfs) are kept after the app closes.
        FilePaperLibraryDataAccess papers = new FilePaperLibraryDataAccess(directory.resolve("papers"));
        FilePdfLibraryDataAccess pdfs = new FilePdfLibraryDataAccess(directory.resolve("pdfs"), papers);
        SignedInWorkspace workspace = createWorkspace(directory, papers, pdfs);
        Path commentsFile =
                Path.of(System.getProperty("csc207.comments.file", directory.resolve("comments.json").toString()));
        workspace.connectComments(new FileCommentDataAccessObject(commentsFile), users::getCurrentUsername);
        return new AccountAppBuilder(users, new Pbkdf2PasswordService(), workspace, workspace::sessionChanged);
    }

    static SignedInWorkspace createWorkspace(Path directory, InMemoryPaperLibraryDataAccess papers) {
        return createWorkspace(directory, papers, new InMemoryPdfLibraryDataAccess(papers));
    }

    static SignedInWorkspace createWorkspace(Path directory, InMemoryPaperLibraryDataAccess papers,
                                             PdfLibraryDataAccess pdfs) {
        return new SignedInWorkspace(directory, papers, pdfs);
    }
}