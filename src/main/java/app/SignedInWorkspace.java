package app;

import data_access.InMemoryPaperLibraryDataAccess;
import data_access.InMemoryPdfLibraryDataAccess;
import entity.PaperLibrary;
import java.awt.BorderLayout;
import java.nio.file.Path;
import javax.swing.JPanel;

/** Mounts the team's tabs after login and removes them on logout. */
final class SignedInWorkspace extends JPanel {
    private final InMemoryPaperLibraryDataAccess papers;
    private final InMemoryPdfLibraryDataAccess pdfs;
    private final GeneWorkspace genes;

    SignedInWorkspace(Path directory, InMemoryPaperLibraryDataAccess papers, InMemoryPdfLibraryDataAccess pdfs) {
        super(new BorderLayout());
        this.papers = papers;
        this.pdfs = pdfs;
        genes = new GeneWorkspace(directory, user -> geneId -> {
            PaperLibrary library = papers.loadLibrary(user);
            return library.getSavedUrls().stream().anyMatch(url -> library.getGeneTags(url).contains(geneId));
        });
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
            add(Main.buildWorkspace(builder), BorderLayout.CENTER);
        }
        revalidate();
        repaint();
    }
}
