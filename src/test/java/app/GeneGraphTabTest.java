package app;

import data_access.GeneDataAccessObject;
import data_access.GeneInteractionDataAccessObject;
import data_access.InMemoryGeneGraphCache;
import data_access.TeamGeneGraphDataAccessObject;
import entity.Gene;
import entity.GeneInteraction;
import interface_adapter.gene.GeneController;
import interface_adapter.gene.GeneInteractionController;
import interface_adapter.gene.GeneInteractionPresenter;
import interface_adapter.gene.GenePresenter;
import java.util.Set;
import javax.swing.JList;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import use_case.gene.GeneFactory;
import use_case.gene.GeneInteractionFactory;
import use_case.gene.GeneInteractionInteractor;
import use_case.gene.GeneInteractor;
import view.GeneManagementView;

import static app.SwingTestComponents.find;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GeneGraphTabTest {
    @Test
    void showsSavedRelationshipsAndUpdatesWhenGeneManagementChanges() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            GeneDataAccessObject genes = new GeneDataAccessObject();
            GeneInteractionDataAccessObject interactions = new GeneInteractionDataAccessObject();
            Gene alpha = new Gene("a", "Alpha", Set.of());
            Gene beta = new Gene("b", "Beta", Set.of());
            genes.save(alpha);
            genes.save(beta);
            interactions.save(new GeneInteraction("initial", beta, alpha, "inhibits", true, ""));

            GeneManagementBuilder builder = new GeneManagementBuilder(genes, interactions, id -> false);
            GeneManagementView management = builder.build();
            TeamGeneGraphDataAccessObject source = new TeamGeneGraphDataAccessObject(
                    user -> genes.getAllGenes(), user -> interactions.getAllInteractions());
            GeneGraphTab graph = new GeneGraphTab(builder, source, new InMemoryGeneGraphCache(), "Demo");
            GeneInteractionController relationships = new GeneInteractionController(new GeneInteractionInteractor(
                    genes, interactions, new GeneInteractionFactory(),
                    new GeneInteractionPresenter(builder.getInteractionViewModel())));
            GeneController geneController = new GeneController(new GeneInteractor(genes, interactions,
                    id -> false, new GeneFactory(), new GenePresenter(builder.getGeneViewModel())));
            JList<?> rows = find(graph, JList.class, list -> "graph.relationships".equals(list.getName()));
            assertNotNull(rows);
            assertEquals("Beta ⊣ Alpha (inhibits)", rows.getModel().getElementAt(0));

            relationships.deleteInteraction("initial");
            assertEquals(0, rows.getModel().getSize());
            relationships.addInteraction("a", "b", "ACTIVATES", null, true, "");
            assertEquals(1, rows.getModel().getSize());
            assertEquals("Alpha → Beta (activates)", rows.getModel().getElementAt(0));
            String id = interactions.getAllInteractions().get(0).getId();
            relationships.editInteraction(id, "edited link", false, "");
            assertEquals("Alpha — Beta (edited link)", rows.getModel().getElementAt(0));
            geneController.editGene("b", "Gamma", Set.of());
            assertEquals("Alpha — Gamma (edited link)", rows.getModel().getElementAt(0));
            relationships.deleteInteraction(id);
            assertEquals(0, rows.getModel().getSize());

            graph.detach();
            relationships.addInteraction("a", "b", "BINDS", null, false, "");
            assertEquals(0, rows.getModel().getSize());
            management.detachListeners();
        });
    }
}
