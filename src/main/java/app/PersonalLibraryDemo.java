package app;

import data_access.GeneDataAccessObject;
import entity.Gene;
import java.util.Set;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class PersonalLibraryDemo {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Demo fixtures; the integrated app should share the gene management collection.
            final GeneDataAccessObject genes = new GeneDataAccessObject();
            genes.save(new Gene("BRCA1", Set.of()));
            genes.save(new Gene("TP53", Set.of()));
            genes.save(new Gene("BRCA2", Set.of()));
            final JFrame application = new PersonalLibraryAppBuilder("demo-user", genes)
                    .addSearchPaperView()
                    .addOrganizePaperView()
                    .addViewSavedPapersView()
                    .addOrganizePaperUseCase()
                    .addViewSavedPapersUseCase()
                    .addLibraryRemovalUseCase()
                    .build();
            application.pack();
            application.setLocationRelativeTo(null);
            application.setVisible(true);
        });
    }
}
