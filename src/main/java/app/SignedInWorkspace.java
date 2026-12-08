package app;

import data_access.InMemoryPaperLibraryDataAccess;
import data_access.InMemoryPdfLibraryDataAccess;
import entity.PaperLibrary;
import java.awt.BorderLayout;
import java.awt.Component;
import java.nio.file.Path;
import java.util.function.BiConsumer;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import use_case.comments.CommentDataAccessInterface;
import use_case.comments.CurrentUserProvider;
import view.SearchPaperView;

/**
 * Mounts the team's tabs after login and removes them on logout.
 */
final class SignedInWorkspace extends JPanel {
    private final InMemoryPaperLibraryDataAccess papers;
    private final InMemoryPdfLibraryDataAccess pdfs;
    private final GeneWorkspace genes;
    private BiConsumer<SearchPaperView, String> connectPaperComments;

    SignedInWorkspace(Path directory, InMemoryPaperLibraryDataAccess papers, InMemoryPdfLibraryDataAccess pdfs) {
        super(new BorderLayout());
        this.papers = papers;
        this.pdfs = pdfs;
        genes = new GeneWorkspace(directory, user -> geneId -> {
            PaperLibrary library = papers.loadLibrary(user);
            return library.getSavedUrls().stream().anyMatch(url -> library.getGeneTags(url).contains(geneId));
        });
    }

    void connectComments(CommentDataAccessInterface comments, CurrentUserProvider session) {
        connectPaperComments = (view, user) -> SearchPaperApp.connectComments(view, user, comments, session);
    }

    void sessionChanged(String username) {
        removeAll();
        genes.sessionChanged(username);
        if (username != null && !username.isBlank()) {
            AppBuilder builder = new AppBuilder(username, papers, pdfs, genes::getGeneDataAccess) {
                @Override
                public AppBuilder addGeneManagementView() {
                    // Use the signed-in profile in the team's existing genes tab.
                    buildPanel().addTab("genes", genes);
                    return this;
                }
            };
            JTabbedPane tabs = Main.buildWorkspace(builder);
            if (connectPaperComments != null) {
                for (int index = 0; index < tabs.getTabCount(); index++) {
                    Component tab = tabs.getComponentAt(index);
                    if (tab instanceof SearchPaperView) {
                        connectPaperComments.accept((SearchPaperView) tab, username);
                    }
                }
            }
            add(tabs, BorderLayout.CENTER);
        }
        revalidate();
        repaint();
    }
}
