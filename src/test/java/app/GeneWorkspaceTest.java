package app;

import data_access.FileGeneDataAccessObject;
import data_access.FileGeneInteractionDataAccessObject;
import entity.Gene;
import entity.GeneInteraction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GeneWorkspaceTest {
    @TempDir Path root;
    private GeneWorkspace workspace;

    @Test
    void switchingAccountsIsolatesLiveAndCachedRelationships() throws Exception {
        Path a = root.resolve("profiles/41");
        Path b = root.resolve("profiles/42");
        seed(a, "A link");
        seed(b, "B link");
        SwingUtilities.invokeAndWait(() -> {
            workspace = new GeneWorkspace(root);
            workspace.sessionChanged("A");
            JList<?> oldRows = relationships();
            assertOnlyRow("A link");
            JButton oldRefresh = (JButton) find(workspace, "Refresh");
            assertNotNull(oldRefresh);
            workspace.sessionChanged(null);
            oldRefresh.doClick(0);
            assertEquals(0, oldRows.getModel().getSize());
            assertNull(find(workspace, "graph.relationships"));

            workspace.sessionChanged("B");
            assertOnlyRow("B link");
            workspace.sessionChanged("A");
            assertOnlyRow("A link");
            workspace.sessionChanged(null);
        });

        // Neither A nor a new account C can read live records now. Only A has a snapshot.
        Files.writeString(a.resolve("genes.json"), "invalid");
        Path c = Files.createDirectories(root.resolve("profiles/43"));
        Files.writeString(c.resolve("genes.json"), "invalid");
        SwingUtilities.invokeAndWait(() -> {
            workspace.sessionChanged("C");
            assertEquals(0, relationships().getModel().getSize());
            assertTrue(status().contains("no saved snapshot"), status());
            workspace.sessionChanged("A");
            assertOnlyRow("A link");
            assertTrue(status().contains("out of date"), status());
        });
    }

    private void seed(Path profile, String label) {
        FileGeneDataAccessObject genes = new FileGeneDataAccessObject(profile.resolve("genes.json"));
        Gene alpha = new Gene("a", "Alpha", Set.of());
        Gene beta = new Gene("b", "Beta", Set.of());
        genes.save(alpha);
        genes.save(beta);
        new FileGeneInteractionDataAccessObject(profile.resolve("interactions.json"), genes)
                .save(new GeneInteraction("same-id", alpha, beta, label, true, ""));
    }

    private void assertOnlyRow(String label) {
        JList<?> rows = relationships();
        assertEquals(1, rows.getModel().getSize());
        assertEquals("Alpha → Beta (" + label + ")", rows.getModel().getElementAt(0));
    }

    private JList<?> relationships() {
        return (JList<?>) find(workspace, "graph.relationships");
    }

    private String status() {
        return ((JLabel) find(workspace, "graph.status")).getText();
    }

    private Component find(Component component, String name) {
        if (name.equals(component.getName())
                || (component instanceof JButton && name.equals(((JButton) component).getText()))) {
            return component;
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                Component match = find(child, name);
                if (match != null) {
                    return match;
                }
            }
        }
        return null;
    }
}
