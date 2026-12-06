package entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneInteractionTest {

    private final Gene left = new Gene("MDM2", null);
    private final Gene right = new Gene("TP53", null);

    @Test
    void testCreateInteraction() {
        GeneInteraction interaction = new GeneInteraction(
                left, right, "inhibits", true, "Test description");

        assertNotNull(interaction.getId());
        assertSame(left, interaction.getLeftGene());
        assertSame(right, interaction.getRightGene());
        assertEquals("inhibits", interaction.getRelationshipName());
        assertTrue(interaction.isDirected());
        assertEquals("Test description", interaction.getDescription());
    }

    @Test
    void testRestoreInteraction() {
        GeneInteraction interaction = new GeneInteraction(
                "interaction-001", left, right,
                "binds", false, null);

        assertEquals("interaction-001", interaction.getId());
        assertFalse(interaction.isDirected());
    }

    @Test
    void testEditInteraction() {
        GeneInteraction interaction = new GeneInteraction(
                left, right, "inhibits", true, null);

        String originalId = interaction.getId();

        interaction.setRelationshipName("binds");
        interaction.setDirected(false);
        interaction.setDescription("Updated description");

        assertEquals(originalId, interaction.getId());
        assertEquals("binds", interaction.getRelationshipName());
        assertFalse(interaction.isDirected());
        assertEquals("Updated description",
                interaction.getDescription());
    }

    @Test
    void testSelfInteraction() {
        GeneInteraction interaction = new GeneInteraction(
                left, left, "autoregulates", true, null);

        assertSame(left, interaction.getLeftGene());
        assertSame(left, interaction.getRightGene());
    }

    @Test
    void testInvalidGenes() {
        assertThrows(IllegalArgumentException.class,
                () -> new GeneInteraction(
                        null, right, "binds", false, null));

        assertThrows(IllegalArgumentException.class,
                () -> new GeneInteraction(
                        left, null, "binds", false, null));
    }

    @Test
    void testInvalidRelationshipName() {
        assertThrows(IllegalArgumentException.class,
                () -> new GeneInteraction(
                        left, right, "", true, null));

        GeneInteraction interaction = new GeneInteraction(
                left, right, "binds", false, null);

        assertThrows(IllegalArgumentException.class,
                () -> interaction.setRelationshipName(null));
    }

    @Test
    void testGeneRenamePreservesRelationship() {
        GeneInteraction interaction = new GeneInteraction(
                left, right, "inhibits", true, null);

        right.setName("P53");

        assertEquals("P53", interaction.getRightGene().getName());
    }
}