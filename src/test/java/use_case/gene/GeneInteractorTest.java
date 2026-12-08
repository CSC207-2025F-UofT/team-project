package use_case.gene;

import data_access.GeneDataAccessObject;
import data_access.GeneInteractionDataAccessObject;
import entity.Gene;
import entity.GeneInteraction;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneInteractorTest {

    private GeneDataAccessObject geneDAO;
    private GeneInteractionDataAccessObject interactionDAO;
    private GeneInteractor interactor;
    private TestPresenter presenter;
    private boolean hasPapers;

    @BeforeEach
    void setUp() {
        geneDAO = new GeneDataAccessObject();
        interactionDAO = new GeneInteractionDataAccessObject();
        presenter = new TestPresenter();
        hasPapers = false;

        interactor = new GeneInteractor(
                geneDAO,
                interactionDAO,
                id -> hasPapers,
                new GeneFactory(),
                presenter);
    }

    @Test
    void testAddGene() {
        interactor.addGene(
                new AddGeneInputData("TP53", Set.of("Trp53")));

        assertTrue(geneDAO.existsByName("TP53"));
        assertNotNull(presenter.outputData);
        assertTrue(presenter.outputData.isDataChanged());
        assertEquals(1, presenter.outputData.getGenes().size());
    }

    @Test
    void testDuplicateGene() {
        geneDAO.save(new Gene("TP53", null));

        interactor.addGene(
                new AddGeneInputData("TP53", null));

        assertEquals(1, geneDAO.getAllGenes().size());
        assertNotNull(presenter.errorMessage);
    }

    @Test
    void testInvalidGeneName() {
        interactor.addGene(
                new AddGeneInputData("", null));

        assertTrue(geneDAO.getAllGenes().isEmpty());
        assertNotNull(presenter.errorMessage);
    }

    @Test
    void testEditGene() {
        Gene gene = new Gene("TP53", Set.of("Trp53"));
        geneDAO.save(gene);

        interactor.editGene(new EditGeneInputData(
                gene.getId(), "P53", Set.of("tp53")));

        assertEquals("P53", gene.getName());
        assertEquals(Set.of("tp53"), gene.getOrthologNames());
        assertSame(gene, geneDAO.getGeneById(gene.getId()));
        assertTrue(presenter.outputData.isDataChanged());
    }

    @Test
    void testEditWithoutChangingName() {
        Gene gene = new Gene("TP53", null);
        geneDAO.save(gene);

        interactor.editGene(new EditGeneInputData(
                gene.getId(), "TP53", Set.of("Trp53")));

        assertTrue(gene.containsOrtholog("Trp53"));
        assertNull(presenter.errorMessage);
    }

    @Test
    void testEditToDuplicateName() {
        Gene gene = new Gene("TP53", null);

        geneDAO.save(gene);
        geneDAO.save(new Gene("MDM2", null));

        interactor.editGene(new EditGeneInputData(
                gene.getId(), "MDM2", null));

        assertEquals("TP53", gene.getName());
        assertNotNull(presenter.errorMessage);
    }

    @Test
    void testDeleteGene() {
        Gene gene = new Gene("TP53", null);
        geneDAO.save(gene);

        interactor.deleteGene(
                new DeleteGeneInputData(gene.getId()));

        assertFalse(geneDAO.existsById(gene.getId()));
        assertTrue(presenter.outputData.isDataChanged());
    }

    @Test
    void testDeleteGeneAssociatedWithPaper() {
        Gene gene = new Gene("TP53", null);
        geneDAO.save(gene);

        hasPapers = true;

        interactor.deleteGene(
                new DeleteGeneInputData(gene.getId()));

        assertTrue(geneDAO.existsById(gene.getId()));
        assertNotNull(presenter.errorMessage);
    }

    @Test
    void unavailablePaperReferencesPreventDeletion() {
        Gene gene = new Gene("TP53", null);
        geneDAO.save(gene);
        interactor = new GeneInteractor(geneDAO, interactionDAO,
                id -> {
                    throw new IllegalStateException("Paper library unavailable");
                },
                new GeneFactory(), presenter);

        interactor.deleteGene(new DeleteGeneInputData(gene.getId()));

        assertTrue(geneDAO.existsById(gene.getId()));
        assertTrue(presenter.errorMessage.contains("Could not check paper references"));
    }

    @Test
    void testDeleteGeneAssociatedWithInteraction() {
        Gene left = new Gene("MDM2", null);
        Gene right = new Gene("TP53", null);

        geneDAO.save(left);
        geneDAO.save(right);

        interactionDAO.save(new GeneInteraction(
                left, right, "inhibits", true, null));

        interactor.deleteGene(
                new DeleteGeneInputData(right.getId()));

        assertTrue(geneDAO.existsById(right.getId()));
        assertNotNull(presenter.errorMessage);
    }

    @Test
    void testDeleteMissingGene() {
        interactor.deleteGene(
                new DeleteGeneInputData("unknown"));

        assertNotNull(presenter.errorMessage);
    }

    @Test
    void testSearchByOrtholog() {
        geneDAO.save(new Gene("TP53", Set.of("Trp53")));
        geneDAO.save(new Gene("MDM2", null));

        interactor.searchGene(
                new SearchGeneInputData("trp53"));

        assertEquals(1, presenter.outputData.getGenes().size());

        assertEquals("TP53",
                presenter.outputData.getGenes().get(0).getName());

        assertFalse(presenter.outputData.isDataChanged());
    }

    @Test
    void testGetAllGenes() {
        geneDAO.save(new Gene("TP53", null));
        geneDAO.save(new Gene("MDM2", null));

        interactor.getAllGenes();

        assertEquals(2, presenter.outputData.getGenes().size());
        assertFalse(presenter.outputData.isDataChanged());
    }

    private static class TestPresenter
            implements GeneOutputBoundary {

        private GeneOutputData outputData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(GeneOutputData outputData) {
            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
