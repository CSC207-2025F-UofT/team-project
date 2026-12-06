package data_access;

import entity.Gene;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneDataAccessObjectTest {

    private GeneDataAccessObject dao;
    private Gene tp53;
    private Gene mdm2;

    @BeforeEach
    void setUp() {
        dao = new GeneDataAccessObject();

        tp53 = new Gene("TP53", Set.of("Trp53", "tp53"));
        mdm2 = new Gene("MDM2", Set.of("Mdm2"));

        dao.save(tp53);
        dao.save(mdm2);
    }

    @Test
    void testSaveAndRetrieve() {
        assertEquals(2, dao.getAllGenes().size());
        assertSame(tp53, dao.getGeneById(tp53.getId()));
        assertSame(tp53, dao.getGeneByName("TP53"));
    }

    @Test
    void testDeleteGene() {
        dao.delete(tp53.getId());

        assertFalse(dao.existsById(tp53.getId()));
        assertFalse(dao.existsByName("TP53"));
        assertEquals(1, dao.getAllGenes().size());
    }

    @Test
    void testUpdateGene() {
        String originalId = tp53.getId();

        tp53.setName("P53");
        dao.save(tp53);

        assertEquals(2, dao.getAllGenes().size());
        assertEquals("P53", dao.getGeneById(originalId).getName());
        assertFalse(dao.existsByName("TP53"));
        assertTrue(dao.existsByName("P53"));
    }

    @Test
    void testExactMatchIsCaseSensitive() {
        assertTrue(dao.existsByName("TP53"));
        assertFalse(dao.existsByName("tp53"));

        dao.save(new Gene("tp53", null));

        assertTrue(dao.existsByName("TP53"));
        assertTrue(dao.existsByName("tp53"));
        assertEquals(3, dao.getAllGenes().size());
    }

    @Test
    void testPartialSearchIsCaseInsensitive() {
        List<Gene> results = dao.searchGene("tp");

        assertTrue(results.contains(tp53));
        assertFalse(results.contains(mdm2));
    }

    @Test
    void testOrthologSearch() {
        List<Gene> results = dao.searchGene("TRP53");

        assertEquals(1, results.size());
        assertSame(tp53, results.get(0));
    }

    @Test
    void testSearchDoesNotReturnDuplicates() {
        List<Gene> results = dao.searchGene("tp53");

        assertEquals(1, results.size());
        assertSame(tp53, results.get(0));
    }

    @Test
    void testMissingGene() {
        assertNull(dao.getGeneById("unknown"));
        assertNull(dao.getGeneByName("unknown"));
        assertFalse(dao.existsById("unknown"));
        assertTrue(dao.searchGene("unknown").isEmpty());
    }

    @Test
    void testDefensiveCopy() {
        List<Gene> genes = dao.getAllGenes();
        genes.clear();

        assertEquals(2, dao.getAllGenes().size());
    }
}