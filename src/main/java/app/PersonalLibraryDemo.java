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
                    .addSavePaperView()
                    .addRemovePaperView()
                    .addOrganizePaperView()
                    .addViewSavedPapersView()
                    .addSavePaperUseCase()
                    .addRemovePaperUseCase()
                    .addOrganizePaperUseCase()
                    .addViewSavedPapersUseCase()
                    .setSearchResults(java.util.List.of(
                            new entity.Paper(
                                    "Demo paper",
                                    java.util.List.of("Demo author"),
                                    "https://pubmed.ncbi.nlm.nih.gov/31452104/",
                                    java.util.List.of()
                            ),
                            // Demo titles and authors are placeholders for testing different links.
                            new entity.Paper(
                                    "Demo paper 2",
                                    java.util.List.of("Demo author 2"),
                                    "https://pubmed.ncbi.nlm.nih.gov/22745249/",
                                    java.util.List.of()
                            ),
                            new entity.Paper(
                                    "Demo paper 3",
                                    java.util.List.of("Demo author 3"),
                                    "https://pubmed.ncbi.nlm.nih.gov/23287718/",
                                    java.util.List.of()
                            ),
                            new entity.Paper(
                                    "Demo paper 4",
                                    java.util.List.of("Demo author 4"),
                                    "https://pubmed.ncbi.nlm.nih.gov/23287722/",
                                    java.util.List.of()
                            )
                    ))
                    .build();
            application.setSize(560, 300);
            application.setLocationRelativeTo(null);
            application.setVisible(true);
        });
    }
}
