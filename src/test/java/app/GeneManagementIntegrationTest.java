package app;

import data_access.GeneDataAccessObject;
import data_access.GeneInteractionDataAccessObject;
import entity.Gene;
import entity.GeneInteraction;
import interface_adapter.gene.GeneController;
import interface_adapter.gene.GeneInteractionController;
import interface_adapter.gene.GeneInteractionPresenter;
import interface_adapter.gene.GeneInteractionViewModel;
import interface_adapter.gene.GenePresenter;
import interface_adapter.gene.GeneViewModel;
import java.util.Set;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import use_case.gene.GeneFactory;
import use_case.gene.GeneInteractionFactory;
import use_case.gene.GeneInteractionInteractor;
import use_case.gene.GeneInteractor;
import view.GeneManagementView;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class GeneManagementIntegrationTest {

    @Test
    void testAutomaticInteractionRefresh() throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            GeneDataAccessObject geneDAO =
                    new GeneDataAccessObject();

            GeneInteractionDataAccessObject interactionDAO =
                    new GeneInteractionDataAccessObject();

            GeneViewModel geneViewModel =
                    new GeneViewModel();

            GeneInteractionViewModel interactionViewModel =
                    new GeneInteractionViewModel();

            GeneController geneController =
                    new GeneController(
                            new GeneInteractor(
                                    geneDAO,
                                    interactionDAO,
                                    id -> false,
                                    new GeneFactory(),
                                    new GenePresenter(geneViewModel)));

            GeneInteractionController interactionController =
                    new GeneInteractionController(
                            new GeneInteractionInteractor(
                                    geneDAO,
                                    interactionDAO,
                                    new GeneInteractionFactory(),
                                    new GeneInteractionPresenter(
                                            interactionViewModel)));

            GeneManagementView view =
                    new GeneManagementView(
                            geneController,
                            interactionController,
                            geneViewModel,
                            interactionViewModel);

            view.refreshData();

            geneController.addGene("MDM2", Set.of());
            geneController.addGene("TP53", Set.of("Trp53"));

            String leftId =
                    geneDAO.getGeneByName("MDM2").getId();

            String rightId =
                    geneDAO.getGeneByName("TP53").getId();

            interactionController.addInteraction(
                    leftId, rightId,
                    "INHIBITS", null, true, "");

            assertEquals("TP53",
                    interactionViewModel.getState()
                            .getInteractions().get(0)
                            .getRightGeneName());

            geneController.editGene(
                    rightId, "P53", Set.of("Trp53"));

            assertEquals("P53",
                    interactionViewModel.getState()
                            .getInteractions().get(0)
                            .getRightGeneName());

            view.detachListeners();
        });
    }

    @Test
    void testBuilderLoadsExistingData() throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            GeneDataAccessObject geneDAO =
                    new GeneDataAccessObject();

            GeneInteractionDataAccessObject interactionDAO =
                    new GeneInteractionDataAccessObject();

            Gene left = new Gene("MDM2", null);
            Gene right = new Gene("TP53", null);

            geneDAO.save(left);
            geneDAO.save(right);

            interactionDAO.save(new GeneInteraction(
                    left, right, "inhibits", true, null));

            GeneManagementBuilder builder =
                    new GeneManagementBuilder(
                            geneDAO, interactionDAO, id -> false);

            GeneManagementView view = builder.build();

            assertEquals(2,
                    builder.getGeneViewModel()
                            .getState().getGenes().size());

            assertEquals(1,
                    builder.getInteractionViewModel()
                            .getState().getInteractions().size());

            assertSame(view, builder.build());

            view.detachListeners();
        });
    }
}