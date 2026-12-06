package entity;

import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneTest {

    @Test
    void testCreateGene() {
        Gene gene = new Gene("TP53", null);

        assertEquals("TP53", gene.getName());
        assertNotNull(gene.getId());
        assertFalse(gene.getId().isEmpty());
        assertTrue(gene.getOrthologNames().isEmpty());
    }

    @Test
    void testUniqueIds() {
        Gene first = new Gene("TP53", null);
        Gene second = new Gene("MDM2", null);

        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void testRestoreGene() {
        Gene gene = new Gene("gene-001", "TP53",
                Set.of("Trp53", "tp53"));

        assertEquals("gene-001", gene.getId());
        assertEquals(Set.of("Trp53", "tp53"),
                gene.getOrthologNames());
    }

    @Test
    void testRenamePreservesId() {
        Gene gene = new Gene("TP53", null);
        String originalId = gene.getId();

        gene.setName("P53");

        assertEquals("P53", gene.getName());
        assertEquals(originalId, gene.getId());
    }

    @Test
    void testOrthologManagement() {
        Gene gene = new Gene("TP53", null);

        gene.addOrtholog(" Trp53 ");
        gene.addOrtholog("Trp53");

        assertTrue(gene.containsOrtholog("Trp53"));
        assertEquals(1, gene.getOrthologNames().size());

        gene.removeOrtholog("Trp53");

        assertFalse(gene.containsOrtholog("Trp53"));
    }

    @Test
    void testInvalidNames() {
        assertThrows(IllegalArgumentException.class,
                () -> new Gene("", null));

        assertThrows(IllegalArgumentException.class,
                () -> new Gene(null, null));

        Gene gene = new Gene("TP53", null);

        assertThrows(IllegalArgumentException.class,
                () -> gene.setName("   "));

        assertThrows(IllegalArgumentException.class,
                () -> gene.addOrtholog(""));
    }

    @Test
    void testDefensiveCopy() {
        Gene gene = new Gene("TP53", Set.of("Trp53"));

        Set<String> orthologs = gene.getOrthologNames();
        orthologs.clear();

        assertTrue(gene.containsOrtholog("Trp53"));
    }
}