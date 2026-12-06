package app;

import data_access.FileCommentDataAccessObject;
import data_access.FileUserDataAccessObject;
import data_access.InMemoryPaperLibraryDataAccess;
import data_access.InMemoryPdfLibraryDataAccess;
import data_access.Pbkdf2PasswordService;
import java.nio.file.Path;

/**
 * Connects login and logout to the team's workspace.
 */
public final class TeamIntegrationMain {
    public static void main(String[] args) {
        Main.main(args);
    }

    static AccountAppBuilder createWorkspace(Path directory) {
        FileUserDataAccessObject users = new FileUserDataAccessObject(directory.resolve("accounts.properties"));
        SignedInWorkspace workspace = createWorkspace(directory, new InMemoryPaperLibraryDataAccess());
        Path commentsFile =
                Path.of(System.getProperty("csc207.comments.file", directory.resolve("comments.json").toString()));
        workspace.connectComments(new FileCommentDataAccessObject(commentsFile), users::getCurrentUsername);
        return new AccountAppBuilder(users, new Pbkdf2PasswordService(), workspace, workspace::sessionChanged);
    }

    static SignedInWorkspace createWorkspace(Path directory, InMemoryPaperLibraryDataAccess papers) {
        return createWorkspace(directory, papers, new InMemoryPdfLibraryDataAccess(papers));
    }

    static SignedInWorkspace createWorkspace(Path directory, InMemoryPaperLibraryDataAccess papers,
                                             InMemoryPdfLibraryDataAccess pdfs) {
        return new SignedInWorkspace(directory, papers, pdfs);
    }
}
