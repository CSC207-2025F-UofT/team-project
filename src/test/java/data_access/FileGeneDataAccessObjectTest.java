package data_access;

import entity.Gene;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileGeneDataAccessObjectTest {

    @TempDir
    Path tempDirectory;

    @Test
    void testSaveAndLoadGene() {

        Path file = tempDirectory.resolve("genes.json");

        FileGeneDataAccessObject dao =
                new FileGeneDataAccessObject(file);

        Gene gene = new Gene("TP53", Set.of("Trp53"));

        dao.save(gene);

        assertTrue(Files.exists(file));

        FileGeneDataAccessObject reloadedDAO =
                new FileGeneDataAccessObject(file);

        Gene loadedGene =
                reloadedDAO.getGeneById(gene.getId());

        assertNotNull(loadedGene);
        assertEquals(gene.getId(), loadedGene.getId());
        assertEquals("TP53", loadedGene.getName());

        assertEquals(Set.of("Trp53"),
                loadedGene.getOrthologNames());
    }

    @Test
    void testEditAndReloadGene() {

        Path file = tempDirectory.resolve("genes.json");

        FileGeneDataAccessObject dao =
                new FileGeneDataAccessObject(file);

        Gene gene = new Gene("TP53", null);

        dao.save(gene);

        gene.setName("P53");
        gene.addOrtholog("Trp53");

        dao.save(gene);

        FileGeneDataAccessObject reloadedDAO =
                new FileGeneDataAccessObject(file);

        Gene loadedGene =
                reloadedDAO.getGeneById(gene.getId());

        assertEquals("P53", loadedGene.getName());
        assertTrue(loadedGene.containsOrtholog("Trp53"));

        assertEquals(1,
                reloadedDAO.getAllGenes().size());
    }

    @Test
    void testDeleteAndReloadGene() {

        Path file = tempDirectory.resolve("genes.json");

        FileGeneDataAccessObject dao =
                new FileGeneDataAccessObject(file);

        Gene gene = new Gene("TP53", null);

        dao.save(gene);
        dao.delete(gene.getId());

        FileGeneDataAccessObject reloadedDAO =
                new FileGeneDataAccessObject(file);

        assertTrue(reloadedDAO.getAllGenes().isEmpty());
    }

    @Test
    void testMissingFile() {

        Path file = tempDirectory.resolve("missing.json");

        FileGeneDataAccessObject dao =
                new FileGeneDataAccessObject(file);

        assertTrue(dao.getAllGenes().isEmpty());
    }

    @Test
    void testSeparateUserStorage() {

        FileGeneDataAccessObject firstUserDAO =
                new FileGeneDataAccessObject(
                        tempDirectory.resolve("user1/genes.json"));

        FileGeneDataAccessObject secondUserDAO =
                new FileGeneDataAccessObject(
                        tempDirectory.resolve("user2/genes.json"));

        firstUserDAO.save(new Gene("TP53", null));
        secondUserDAO.save(new Gene("MDM2", null));

        FileGeneDataAccessObject reloadedFirstUser =
                new FileGeneDataAccessObject(
                        tempDirectory.resolve("user1/genes.json"));

        FileGeneDataAccessObject reloadedSecondUser =
                new FileGeneDataAccessObject(
                        tempDirectory.resolve("user2/genes.json"));

        assertTrue(reloadedFirstUser.existsByName("TP53"));
        assertFalse(reloadedFirstUser.existsByName("MDM2"));

        assertTrue(reloadedSecondUser.existsByName("MDM2"));
        assertFalse(reloadedSecondUser.existsByName("TP53"));
    }
}