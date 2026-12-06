package data_access;

import entity.Gene;
import entity.GeneInteraction;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneInteractionDataAccessObjectTest {

    private GeneInteractionDataAccessObject dao;

    private Gene tp53;
    private Gene mdm2;
    private Gene brca1;

    private GeneInteraction first;
    private GeneInteraction second;
    private GeneInteraction third;
    private GeneInteraction fourth;

    @BeforeEach
    void setUp() {
        dao = new GeneInteractionDataAccessObject();

        tp53 = new Gene("TP53", null);
        mdm2 = new Gene("MDM2", null);
        brca1 = new Gene("BRCA1", null);

        first = new GeneInteraction(
                mdm2, tp53, "inhibits", true, null);

        second = new GeneInteraction(
                tp53, mdm2, "activates", true, null);

        third = new GeneInteraction(
                mdm2, tp53, "binds", false, null);

        fourth = new GeneInteraction(
                tp53, brca1, "regulates", true, null);

        dao.save(first);
        dao.save(second);
        dao.save(third);
        dao.save(fourth);
    }

    @Test
    void testSaveAndRetrieve() {
        assertEquals(4, dao.getAllInteractions().size());
        assertTrue(dao.existsById(first.getId()));
        assertSame(first, dao.getInteractionById(first.getId()));
    }

    @Test
    void testDeleteInteraction() {
        dao.delete(first.getId());

        assertFalse(dao.existsById(first.getId()));
        assertTrue(dao.existsById(second.getId()));
        assertEquals(3, dao.getAllInteractions().size());
    }

    @Test
    void testUpdateInteraction() {
        String originalId = first.getId();

        first.setRelationshipName("suppresses");
        dao.save(first);

        assertEquals(4, dao.getAllInteractions().size());
        assertEquals("suppresses",
                dao.getInteractionById(originalId)
                        .getRelationshipName());
    }

    @Test
    void testGetInteractionsByGeneId() {
        List<GeneInteraction> results =
                dao.getInteractionsByGeneId(mdm2.getId());

        assertEquals(3, results.size());
        assertTrue(results.contains(first));
        assertTrue(results.contains(second));
        assertTrue(results.contains(third));
        assertFalse(results.contains(fourth));
    }

    @Test
    void testGetInteractionsBetweenGenes() {
        List<GeneInteraction> results =
                dao.getInteractionsBetweenGenes(
                        mdm2.getId(), tp53.getId());

        assertEquals(3, results.size());
        assertTrue(results.contains(first));
        assertTrue(results.contains(second));
        assertTrue(results.contains(third));
        assertFalse(results.contains(fourth));
    }

    @Test
    void testReverseQueryReturnsSameResults() {
        List<GeneInteraction> forward =
                dao.getInteractionsBetweenGenes(
                        mdm2.getId(), tp53.getId());

        List<GeneInteraction> backward =
                dao.getInteractionsBetweenGenes(
                        tp53.getId(), mdm2.getId());

        assertEquals(forward, backward);
    }

    @Test
    void testSelfInteraction() {
        GeneInteraction self = new GeneInteraction(
                tp53, tp53, "autoregulates", true, null);

        dao.save(self);

        List<GeneInteraction> results =
                dao.getInteractionsBetweenGenes(
                        tp53.getId(), tp53.getId());

        assertEquals(1, results.size());
        assertSame(self, results.get(0));
    }

    @Test
    void testMissingInteraction() {
        assertNull(dao.getInteractionById("unknown"));
        assertFalse(dao.existsById("unknown"));

        assertTrue(dao.getInteractionsByGeneId("unknown").isEmpty());
    }

    @Test
    void testDefensiveCopy() {
        List<GeneInteraction> results = dao.getAllInteractions();
        results.clear();

        assertEquals(4, dao.getAllInteractions().size());
    }
}