package app;

import data_access.FileGeneDataAccessObject;
import data_access.FileGeneInteractionDataAccessObject;
import data_access.FileUserDataAccessObject;
import data_access.Pbkdf2PasswordService;
import entity.Gene;
import entity.GeneInteraction;
import entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import static org.junit.jupiter.api.Assertions.*;

class AuthenticatedGraphFlowTest {
    @TempDir Path root;
    private JFrame frame;
    private JPanel screens;
    private JTabbedPane workspace;
    private final String password = "only-for-this-test";

    @Test
    void eachLoginSeesOnlyItsOwnLiveAndCachedGraph() throws Exception {
        FileUserDataAccessObject users = new FileUserDataAccessObject(root.resolve("accounts.properties"));
        String hash = new Pbkdf2PasswordService().hash(password);
        for (String user : List.of("A", "B")) users.save(new User(user, hash));
        Path profileA = root.resolve("profiles/41");
        Path profileB = root.resolve("profiles/42");
        boolean headless = GraphicsEnvironment.isHeadless();
        // On a desktop A creates this relationship in the real dialog. CI starts with it saved.
        seed(profileA, "Alpha", "Beta", headless ? "activates" : null, true);
        seed(profileB, "Gamma", "Delta", "B only", false);
        SwingUtilities.invokeAndWait(() -> {
            AccountAppBuilder app = TeamIntegrationMain.createWorkspace(root);
            screens = app.buildPanel();
            if (!headless) {
                frame = app.build();
                frame.setVisible(true);
            }
            workspace = (JTabbedPane) named("workspace.tabs");
            assertEquals(0, workspace.getTabCount());
        });
        try {
            login("A");
            SwingUtilities.invokeAndWait(() -> {
                if (!headless) {
                    assertGraph(null, false);
                    addRelationship();
                }
                assertGraph("Alpha → Beta (activates)", false);
                logout();
            });
            visitAndLogout("B", "Gamma — Delta (B only)", false);
            visitAndLogout(" A ", "Alpha → Beta (activates)", false);
            Files.writeString(profileA.resolve("genes.json"), "invalid test fixture");
            Files.writeString(profileB.resolve("genes.json"), "invalid test fixture");
            visitAndLogout("B", "Gamma — Delta (B only)", true);
            visitAndLogout(" A ", "Alpha → Beta (activates)", true);
        } finally {
            if (frame != null) SwingUtilities.invokeAndWait(frame::dispose);
        }
    }

    private void addRelationship() {
        workspace.setSelectedIndex(workspace.indexOfTab("Manage genes"));
        JPanel interactions = (JPanel) find(workspace, c -> c instanceof JPanel
                && ((JPanel) c).getBorder() instanceof TitledBorder
                && "Gene Interactions".equals(((TitledBorder) ((JPanel) c).getBorder()).getTitle()));
        JButton add = (JButton) find(interactions, c -> c instanceof JButton && "Add".equals(((JButton) c).getText()));
        SwingUtilities.invokeLater(this::submitRelationshipDialog);
        add.doClick(0);
    }

    private void submitRelationshipDialog() {
        JDialog dialog = (JDialog) Arrays.stream(Window.getWindows()).filter(w -> w.isShowing()
                && w instanceof JDialog && "Add Interaction".equals(((JDialog) w).getTitle())).findFirst().orElseThrow();
        JOptionPane option = (JOptionPane) find(dialog, c -> c instanceof JOptionPane);
        JPanel form = (JPanel) option.getMessage();
        try {
            ((JComboBox<?>) form.getComponent(1)).setSelectedItem("Alpha");
            ((JComboBox<?>) form.getComponent(3)).setSelectedItem("Beta");
            ((JComboBox<?>) form.getComponent(5)).setSelectedItem("ACTIVATES");
            option.setValue(JOptionPane.OK_OPTION);
        } finally {
            dialog.dispose();
        }
    }

    private void seed(Path path, String first, String second, String relationship, boolean directed) {
        FileGeneDataAccessObject genes = new FileGeneDataAccessObject(path.resolve("genes.json"));
        Gene left = new Gene("left", first, Set.of());
        Gene right = new Gene("right", second, Set.of());
        genes.save(left);
        genes.save(right);
        if (relationship != null) {
            new FileGeneInteractionDataAccessObject(path.resolve("interactions.json"), genes)
                    .save(new GeneInteraction("edge", left, right, relationship, directed, ""));
        }
    }

    private void login(String owner) throws Exception {
        CountDownLatch complete = new CountDownLatch(1);
        SwingUtilities.invokeAndWait(() -> {
            ((JTextField) named("login.username")).setText(owner);
            ((JPasswordField) named("login.password")).setText(password);
            JButton button = (JButton) named("login.submit");
            button.addPropertyChangeListener("enabled", e -> {
                if (Boolean.TRUE.equals(e.getNewValue())) complete.countDown();
            });
            button.doClick(0);
        });
        assertTrue(complete.await(10, TimeUnit.SECONDS));
        SwingUtilities.invokeAndWait(() -> assertEquals("Signed in as " + owner.trim(),
                ((JLabel) named("session.username")).getText()));
    }

    private void visitAndLogout(String owner, String expected, boolean cached) throws Exception {
        login(owner);
        SwingUtilities.invokeAndWait(() -> {
            assertGraph(expected, cached);
            logout();
        });
    }

    private void assertGraph(String expected, boolean cached) {
        workspace.setSelectedIndex(workspace.indexOfTab("Gene graph"));
        ListModel<?> rows = ((JList<?>) named("graph.relationships")).getModel();
        assertEquals(expected == null ? 0 : 1, rows.getSize());
        if (expected != null) assertEquals(expected, rows.getElementAt(0));
        assertEquals(cached, ((JLabel) named("graph.status")).getText().contains("out of date"));
    }

    private void logout() {
        ((JButton) named("session.logout")).doClick(0);
        assertTrue(named("screen.login").isVisible());
        assertEquals(0, workspace.getTabCount());
        assertNull(named("graph.relationships"));
    }

    private Component named(String name) { return find(screens, c -> name.equals(c.getName())); }

    private static Component find(Component c, Predicate<Component> match) {
        if (match.test(c)) return c;
        if (c instanceof Container) for (Component child : ((Container) c).getComponents()) {
            Component result = find(child, match);
            if (result != null) return result;
        }
        return null;
    }
}
