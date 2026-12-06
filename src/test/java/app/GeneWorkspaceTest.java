package app;

import data_access.FileGeneDataAccessObject;
import data_access.FileGeneInteractionDataAccessObject;
import entity.Gene;
import entity.GeneInteraction;
import interface_adapter.gene.GeneController;
import java.awt.Component;
import java.awt.Container;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import view.GeneManagementView;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneWorkspaceTest {
    @TempDir
    Path root;
    private GeneWorkspace workspace;

    @Test
    void switchingAccountsAndRestartingIsolatesLiveAndCachedRelationships() throws Exception {
        Path a = root.resolve("profiles/41");
        Path b = root.resolve("profiles/61");
        seed(a, "A link");
        seed(b, "B link");
        SwingUtilities.invokeAndWait(() -> {
            workspace = new GeneWorkspace(root, user -> id -> false);
            workspace.sessionChanged("A");
            JList<?> oldRows = relationships();
            assertOnlyRow("A link");
            JButton oldRefresh = (JButton) find(workspace, "Refresh");
            assertNotNull(oldRefresh);
            workspace.sessionChanged(null);
            oldRefresh.doClick(0);
            assertEquals(0, oldRows.getModel().getSize());
            assertNull(find(workspace, "graph.relationships"));

            workspace.sessionChanged("a");
            assertOnlyRow("B link");
            workspace.sessionChanged("A");
            assertOnlyRow("A link");
            workspace.sessionChanged(null);
        });

        // After restarting, both existing accounts have snapshots and the new account has none.
        Files.writeString(a.resolve("genes.json"), "invalid");
        Files.writeString(b.resolve("genes.json"), "invalid");
        Path c = Files.createDirectories(root.resolve("profiles/43"));
        Files.writeString(c.resolve("genes.json"), "invalid");
        SwingUtilities.invokeAndWait(() -> {
            workspace = new GeneWorkspace(root, user -> id -> false);
            workspace.sessionChanged("C");
            assertEquals(0, relationships().getModel().getSize());
            assertTrue(status().contains("no saved snapshot"), status());
            workspace.sessionChanged("A");
            assertOnlyRow("A link");
            assertTrue(status().contains("out of date"), status());
            workspace.sessionChanged("a");
            assertOnlyRow("B link");
            assertTrue(status().contains("out of date"), status());
        });
    }

    @Test
    void deletionChecksTheCurrentAccountsPaperReferences() throws Exception {
        Path alice = root.resolve("profiles/41/genes.json");
        Path bob = root.resolve("profiles/42/genes.json");
        for (Path path : new Path[] {alice, bob}) {
            new FileGeneDataAccessObject(path).save(new Gene("g", "Gamma", Set.of()));
        }
        SwingUtilities.invokeAndWait(() -> {
            workspace = new GeneWorkspace(root, user -> id -> user.equals("A") && id.equals("g"));
            workspace.sessionChanged("A");
            managementController().deleteGene("g");
            workspace.sessionChanged("B");
            managementController().deleteGene("g");
        });
        assertTrue(new FileGeneDataAccessObject(alice).existsById("g"));
        assertFalse(new FileGeneDataAccessObject(bob).existsById("g"));
    }

    // Exercise the controller installed in the active tab without opening Swing dialogs.
    private GeneController managementController() {
        GeneManagementView management = (GeneManagementView) workspace.getComponentAt(0);
        management.detachListeners();
        try {
            Field controller = GeneManagementView.class.getDeclaredField("geneController");
            controller.setAccessible(true);
            return (GeneController) controller.get(management);
        } catch (ReflectiveOperationException error) {
            throw new AssertionError(error);
        }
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
