package data_access;

import entity.Gene;
import entity.GeneInteraction;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileGeneInteractionDataAccessObjectTest {

    @TempDir
    Path tempDirectory;

    private Path geneFile;
    private Path interactionFile;

    private FileGeneDataAccessObject geneDAO;
    private FileGeneInteractionDataAccessObject interactionDAO;

    private Gene left;
    private Gene right;

    @BeforeEach
    void setUp() {

        geneFile = tempDirectory.resolve("genes.json");

        interactionFile =
                tempDirectory.resolve("interactions.json");

        geneDAO = new FileGeneDataAccessObject(geneFile);

        interactionDAO =
                new FileGeneInteractionDataAccessObject(
                        interactionFile, geneDAO);

        left = new Gene("MDM2", null);
        right = new Gene("TP53", null);

        geneDAO.save(left);
        geneDAO.save(right);
    }

    @Test
    void testSaveAndLoadInteraction() {

        GeneInteraction interaction = createInteraction();

        FileGeneInteractionDataAccessObject reloadedDAO =
                new FileGeneInteractionDataAccessObject(
                        interactionFile, geneDAO);

        GeneInteraction loaded =
                reloadedDAO.getInteractionById(
                        interaction.getId());

        assertNotNull(loaded);
        assertEquals(interaction.getId(), loaded.getId());

        assertEquals("inhibits",
                loaded.getRelationshipName());

        assertTrue(loaded.isDirected());

        assertEquals("Example description",
                loaded.getDescription());

        assertEquals(left.getId(),
                loaded.getLeftGene().getId());

        assertEquals(right.getId(),
                loaded.getRightGene().getId());
    }

    @Test
    void testRestoreSharedGeneReferences() {

        GeneInteraction interaction = createInteraction();

        FileGeneDataAccessObject reloadedGeneDAO =
                new FileGeneDataAccessObject(geneFile);

        FileGeneInteractionDataAccessObject reloadedInteractionDAO =
                new FileGeneInteractionDataAccessObject(
                        interactionFile, reloadedGeneDAO);

        GeneInteraction loaded =
                reloadedInteractionDAO.getInteractionById(
                        interaction.getId());

        Gene loadedLeft =
                reloadedGeneDAO.getGeneById(left.getId());

        Gene loadedRight =
                reloadedGeneDAO.getGeneById(right.getId());

        assertSame(loadedLeft, loaded.getLeftGene());
        assertSame(loadedRight, loaded.getRightGene());

        loadedRight.setName("P53");
        reloadedGeneDAO.save(loadedRight);

        assertEquals("P53",
                loaded.getRightGene().getName());
    }

    @Test
    void testEditAndReloadInteraction() {

        GeneInteraction interaction = createInteraction();

        interaction.setRelationshipName("binds");
        interaction.setDirected(false);
        interaction.setDescription("Updated");

        interactionDAO.save(interaction);

        FileGeneInteractionDataAccessObject reloadedDAO =
                new FileGeneInteractionDataAccessObject(
                        interactionFile, geneDAO);

        GeneInteraction loaded =
                reloadedDAO.getInteractionById(
                        interaction.getId());

        assertEquals("binds", loaded.getRelationshipName());
        assertFalse(loaded.isDirected());
        assertEquals("Updated", loaded.getDescription());

        assertEquals(1,
                reloadedDAO.getAllInteractions().size());
    }

    @Test
    void testDeleteAndReloadInteraction() {

        GeneInteraction interaction = createInteraction();

        interactionDAO.delete(interaction.getId());

        FileGeneInteractionDataAccessObject reloadedDAO =
                new FileGeneInteractionDataAccessObject(
                        interactionFile, geneDAO);

        assertTrue(reloadedDAO.getAllInteractions().isEmpty());
    }

    @Test
    void testMissingReferencedGene() {

        createInteraction();

        GeneDataAccessObject emptyGeneDAO =
                new GeneDataAccessObject();

        assertThrows(IllegalArgumentException.class,
                () -> new FileGeneInteractionDataAccessObject(
                        interactionFile, emptyGeneDAO));
    }

    private GeneInteraction createInteraction() {

        GeneInteraction interaction = new GeneInteraction(
                left, right, "inhibits",
                true, "Example description");

        interactionDAO.save(interaction);

        return interaction;
    }
}