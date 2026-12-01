package use_case.organize_paper;

import data_access.GeneDataAccessObject;
import entity.Gene;
import java.util.Set;

import app.PersonalLibraryAppBuilder;
import entity.Paper;
import java.util.List;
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
                    .addSavePaperView()
                    .addRemovePaperView()
                    .addOrganizePaperView()
                    .addSavePaperUseCase()
                    .addRemovePaperUseCase()
                    .addOrganizePaperUseCase()
                    .setSearchResults(List.of(
                            new Paper("Sample paper one", List.of("Demo author"),
                                    "https://example.com/paper-one", List.of()),
                            new Paper("Sample paper two", List.of("Demo author"),
                                    "https://example.com/paper-two", List.of())))
                    .build();
            application.setTitle("Sample data — Organize Paper by Gene demo");
            application.setSize(850, 420);
            application.setLocationRelativeTo(null);
            application.setVisible(true);
        });
    }
}
