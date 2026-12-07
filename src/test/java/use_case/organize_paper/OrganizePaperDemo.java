package use_case.organize_paper;

import data_access.GeneDataAccessObject;
import entity.Gene;
import java.util.Set;

import app.PersonalLibraryAppBuilder;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class OrganizePaperDemo {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Demo fixtures only; production receives the collection managed by story 3.1.
            final GeneDataAccessObject genes = new GeneDataAccessObject();
            genes.save(new Gene("BRCA1", Set.of()));
            genes.save(new Gene("TP53", Set.of()));
            genes.save(new Gene("BRCA2", Set.of()));
            final JFrame application = new PersonalLibraryAppBuilder("demo-user", genes)
                    .addSearchPaperView()
                    .addOrganizePaperView()
                    .addOrganizePaperUseCase()
                    .addViewSavedPapersView()
                    .addViewSavedPapersUseCase()
                    .addLibraryRemovalUseCase()
                    .build();
            application.setTitle("Search and My Library — Organize Paper by Gene demo");
            application.setSize(1100, 750);
            application.setLocationRelativeTo(null);
            application.setVisible(true);
        });
    }
}
