package use_case.gene;

import entity.Gene;
import entity.GeneInteraction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneInteractionFactoryTest {

    private final GeneInteractionFactory factory =
            new GeneInteractionFactory();

    private final Gene left = new Gene("MDM2", null);
    private final Gene right = new Gene("TP53", null);

    @Test
    void testPresetInteractions() {
        GeneInteraction activation = factory.createPreset(
                left, right, "ACTIVATES", true, null);

        GeneInteraction inhibition = factory.createPreset(
                left, right, "INHIBITS", true, null);

        GeneInteraction binding = factory.createPreset(
                left, right, "BINDS", false, null);

        assertEquals("activates", activation.getRelationshipName());
        assertEquals("inhibits", inhibition.getRelationshipName());
        assertEquals("binds", binding.getRelationshipName());

        assertTrue(activation.isDirected());
        assertTrue(inhibition.isDirected());
        assertFalse(binding.isDirected());
    }

    @Test
    void testOverrideDirection() {
        GeneInteraction interaction = factory.createPreset(
                left, right, "ACTIVATES", false, null);

        assertFalse(interaction.isDirected());
        assertEquals("activates", interaction.getRelationshipName());
    }

    @Test
    void testCustomInteraction() {
        GeneInteraction interaction = factory.createCustom(
                left, right, "phosphorylates", true, "Example");

        assertSame(left, interaction.getLeftGene());
        assertSame(right, interaction.getRightGene());
        assertEquals("phosphorylates",
                interaction.getRelationshipName());
        assertEquals("Example", interaction.getDescription());
        assertTrue(interaction.isDirected());
    }

    @Test
    void testInvalidPreset() {
        assertThrows(IllegalArgumentException.class,
                () -> factory.createPreset(
                        left, right, "UNKNOWN", true, null));
    }

    @Test
    void testInvalidCustomName() {
        assertThrows(IllegalArgumentException.class,
                () -> factory.createCustom(
                        left, right, "", true, null));
    }
}