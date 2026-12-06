package use_case.gene;

import data_access.GeneDataAccessObject;
import data_access.GeneInteractionDataAccessObject;
import entity.Gene;
import entity.GeneInteraction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneInteractionInteractorTest {

    private GeneDataAccessObject geneDAO;
    private GeneInteractionDataAccessObject interactionDAO;

    private GeneInteractionInteractor interactor;
    private TestPresenter presenter;

    private Gene left;
    private Gene right;

    @BeforeEach
    void setUp() {
        geneDAO = new GeneDataAccessObject();
        interactionDAO = new GeneInteractionDataAccessObject();

        presenter = new TestPresenter();

        interactor = new GeneInteractionInteractor(
                geneDAO,
                interactionDAO,
                new GeneInteractionFactory(),
                presenter);

        left = new Gene("MDM2", null);
        right = new Gene("TP53", null);

        geneDAO.save(left);
        geneDAO.save(right);
    }

    @Test
    void testAddPresetInteraction() {
        interactor.addInteraction(
                new AddGeneInteractionInputData(
                        left.getId(),
                        right.getId(),
                        "INHIBITS",
                        null,
                        true,
                        null));

        assertEquals(1,
                interactionDAO.getAllInteractions().size());

        GeneInteraction interaction =
                interactionDAO.getAllInteractions().get(0);

        assertEquals("inhibits",
                interaction.getRelationshipName());

        assertSame(left, interaction.getLeftGene());
        assertSame(right, interaction.getRightGene());

        assertTrue(presenter.outputData.isDataChanged());
    }

    @Test
    void testAddCustomInteraction() {
        interactor.addInteraction(
                new AddGeneInteractionInputData(
                        left.getId(),
                        right.getId(),
                        "CUSTOM",
                        "phosphorylates",
                        true,
                        null));

        GeneInteraction interaction =
                interactionDAO.getAllInteractions().get(0);

        assertEquals("phosphorylates",
                interaction.getRelationshipName());
    }

    @Test
    void testAddWithMissingGene() {
        interactor.addInteraction(
                new AddGeneInteractionInputData(
                        "unknown",
                        right.getId(),
                        "BINDS",
                        null,
                        false,
                        null));

        assertTrue(
                interactionDAO.getAllInteractions().isEmpty());

        assertNotNull(presenter.errorMessage);
    }

    @Test
    void testAddWithInvalidPreset() {
        interactor.addInteraction(
                new AddGeneInteractionInputData(
                        left.getId(),
                        right.getId(),
                        "UNKNOWN",
                        null,
                        true,
                        null));

        assertTrue(
                interactionDAO.getAllInteractions().isEmpty());

        assertNotNull(presenter.errorMessage);
    }

    @Test
    void testEditInteraction() {
        GeneInteraction interaction = createTestInteraction();

        String originalId = interaction.getId();

        interactor.editInteraction(
                new EditGeneInteractionInputData(
                        originalId,
                        "binds",
                        false,
                        "Updated description"));

        assertEquals("binds",
                interaction.getRelationshipName());

        assertFalse(interaction.isDirected());

        assertEquals("Updated description",
                interaction.getDescription());

        assertEquals(originalId, interaction.getId());

        assertSame(interaction,
                interactionDAO.getInteractionById(originalId));

        assertTrue(presenter.outputData.isDataChanged());
    }

    @Test
    void testEditWithInvalidName() {
        GeneInteraction interaction = createTestInteraction();

        interactor.editInteraction(
                new EditGeneInteractionInputData(
                        interaction.getId(),
                        "",
                        false,
                        null));

        assertEquals("inhibits",
                interaction.getRelationshipName());

        assertTrue(interaction.isDirected());
        assertNotNull(presenter.errorMessage);
    }

    @Test
    void testDeleteInteraction() {
        GeneInteraction interaction = createTestInteraction();

        interactor.deleteInteraction(
                new DeleteGeneInteractionInputData(
                        interaction.getId()));

        assertFalse(
                interactionDAO.existsById(interaction.getId()));

        assertTrue(presenter.outputData.isDataChanged());
    }

    @Test
    void testDeleteMissingInteraction() {
        interactor.deleteInteraction(
                new DeleteGeneInteractionInputData("unknown"));

        assertNotNull(presenter.errorMessage);
    }

    @Test
    void testGetAllInteractions() {
        createTestInteraction();

        interactor.getAllInteractions();

        assertEquals(1,
                presenter.outputData.getInteractions().size());

        assertFalse(presenter.outputData.isDataChanged());
    }

    @Test
    void testRefreshAfterGeneRename() {
        createTestInteraction();

        right.setName("P53");
        geneDAO.save(right);

        interactor.getAllInteractions();

        assertEquals("P53",
                presenter.outputData.getInteractions()
                        .get(0).getRightGeneName());
    }

    private GeneInteraction createTestInteraction() {

        GeneInteraction interaction = new GeneInteraction(
                left, right, "inhibits", true, null);

        interactionDAO.save(interaction);

        return interaction;
    }

    private static class TestPresenter
            implements GeneInteractionOutputBoundary {

        private GeneInteractionOutputData outputData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(
                GeneInteractionOutputData outputData) {

            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}