package view;

import entity.GeneGraph;
import org.junit.jupiter.api.Test;

import javax.swing.JComponent;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneGraphViewTest {
    @Test
    void keyboardSelectionKeepsTheGeneByIdAndClearsRemovedOrUnavailableDetails() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            GeneGraphView view = new GeneGraphView();
            GeneGraph.Node alpha = new GeneGraph.Node("g-a", "Alpha", "First description");
            GeneGraph.Node isolated = new GeneGraph.Node("g-i", "Isolated", "A lone gene");
            view.showGraph(new GeneGraph("Graph", "", false, List.of(alpha, isolated), List.of()), "");
            JComboBox<?> genes = (JComboBox<?>) named(view, "graph.genes");
            JTextArea details = (JTextArea) named(view, "graph.geneDetails");
            assertTrue(genes.isFocusable());
            assertTrue(genes.selectWithKeyChar('i'));
            assertTrue(details.getText().contains("Isolated (g-i)"));
            assertTrue(details.getText().contains("A lone gene"));
            assertTrue(details.getText().contains("No recorded relationships."));

            GeneGraph.Node renamed = new GeneGraph.Node("g-i", "Renamed", "Updated description");
            view.showGraph(new GeneGraph("Graph", "", false, List.of(renamed, alpha), List.of()), "");
            assertEquals(1, genes.getSelectedIndex());
            assertTrue(details.getText().contains("Renamed (g-i)"));
            assertTrue(details.getText().contains("Updated description"));

            view.showGraph(new GeneGraph("Graph", "", false, List.of(alpha), List.of()), "");
            assertEquals(0, genes.getSelectedIndex());
            assertFalse(details.getText().contains("g-i"));
            genes.setSelectedIndex(1);
            view.showError("Could not load the graph.");
            assertFalse(details.getText().contains("First description"));
            assertTrue(genes.getItemCount() <= 1);
        });
    }

    @Test
    void clickingAGeneHighlightsOnlyItsIncomingAndOutgoingEdges() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            GeneGraphView view = new GeneGraphView();
            List<GeneGraph.Node> nodes = List.of(new GeneGraph.Node("top", "Top", ""),
                    new GeneGraph.Node("right", "Right", ""), new GeneGraph.Node("bottom", "Bottom", ""),
                    new GeneGraph.Node("left", "Left", ""));
            List<GeneGraph.Edge> edges = List.of(new GeneGraph.Edge("out", "top", "right", "outgoing", true),
                    new GeneGraph.Edge("in", "bottom", "top", "incoming", true),
                    new GeneGraph.Edge("other", "right", "bottom", "unrelated", false));
            view.showGraph(new GeneGraph("Graph", "", false, nodes, edges), "");
            JComponent diagram = diagram(view);
            BufferedImage allGenes = render(diagram);
            diagram.dispatchEvent(new MouseEvent(diagram, MouseEvent.MOUSE_CLICKED, 0L, 0,
                    150, 60, 1, false, MouseEvent.BUTTON1));
            assertEquals(1, ((JComboBox<?>) named(view, "graph.genes")).getSelectedIndex());
            String details = ((JTextArea) named(view, "graph.geneDetails")).getText();
            assertTrue(details.contains("Top → Right (outgoing)"));
            assertTrue(details.contains("Bottom → Top (incoming)"));
            assertFalse(details.contains("unrelated"));

            BufferedImage selected = render(diagram);
            // Examine the middle of each edge, away from node fills, labels and arrowheads.
            assertTrue(changedNear(allGenes, selected, 195, 105), "Outgoing edge");
            assertTrue(changedNear(allGenes, selected, 150, 150), "Incoming edge");
            assertFalse(changedNear(allGenes, selected, 195, 195), "Unrelated edge");
        });
    }

    private static Component named(Container root, String name) {
        for (Component child : root.getComponents()) {
            if (name.equals(child.getName())) {
                return child;
            }
            if (child instanceof Container) {
                Component found = named((Container) child, name);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static boolean changedNear(BufferedImage first, BufferedImage second, int x, int y) {
        for (int row = y - 4; row <= y + 4; row++) {
            for (int column = x - 4; column <= x + 4; column++) {
                if (first.getRGB(column, row) != second.getRGB(column, row)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Test
    void refreshKeepsTheSelectedRelationshipWhenRowsMoveOrLabelsChange() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            GeneGraphView view = new GeneGraphView();
            List<GeneGraph.Node> nodes = List.of(new GeneGraph.Node("a", "A", ""));
            GeneGraph.Edge first = new GeneGraph.Edge("1", "a", "a", "First", false);
            GeneGraph.Edge second = new GeneGraph.Edge("2", "a", "a", "Second", false);
            view.showGraph(new GeneGraph("Graph", "", false, nodes, List.of(first, second)), "");
            JList<?> rows = (JList<?>) named(view, "graph.relationships");
            rows.setSelectedIndex(1);

            GeneGraph.Edge renamed = new GeneGraph.Edge("2", "a", "a", "Renamed", true);
            view.showGraph(new GeneGraph("Graph", "", false, nodes, List.of(renamed, first)), "");
            assertEquals(0, rows.getSelectedIndex());
            assertEquals("A → A (Renamed)", rows.getSelectedValue());

            view.showGraph(new GeneGraph("Graph", "", false, nodes, List.of(first)), "");
            assertTrue(rows.isSelectionEmpty());
        });
    }

    @Test
    void parallelRelationshipsFollowSeparatePathsAndArrowsPointToTheirTargets() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            GeneGraph.Edge forward = new GeneGraph.Edge("1", "a", "b", "activates", true);
            GeneGraph.Edge parallel = new GeneGraph.Edge("2", "a", "b", "binds", true);
            GeneGraph.Edge reverse = new GeneGraph.Edge("2", "b", "a", "binds", true);
            // The two nodes lie on a vertical line. Count the paths crossing the middle row.
            assertEquals(1, crossings(draw(forward), false));
            assertEquals(2, crossings(draw(forward, parallel), false));
            BufferedImage arrows = draw(forward, reverse);
            assertEquals(2, crossings(arrows, false));
            BufferedImage lines = draw(new GeneGraph.Edge("1", "a", "b", "activates", false),
                    new GeneGraph.Edge("2", "b", "a", "binds", false));
            assertTrue(differentRows(arrows, lines, 0, 150), "Arrowhead at the top gene");
            assertTrue(differentRows(arrows, lines, 150, 300), "Arrowhead at the bottom gene");
        });
    }

    @Test
    void inhibitionHasAPerpendicularCapOnlyAtTheTarget() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            // A is at (150, 60) and B at (150, 240), so the cap must be horizontal.
            BufferedImage plain = draw(new GeneGraph.Edge("1", "a", "b", "binds", false));
            BufferedImage activation = draw(new GeneGraph.Edge("1", "a", "b", "activates", true));
            BufferedImage forward = draw(new GeneGraph.Edge("1", "a", "b", "inhibits", true));
            BufferedImage reverse = draw(new GeneGraph.Edge("1", "b", "a", "INHIBITION", true));

            assertTrue(hasHorizontalCap(forward, plain, 150, 210, 240));
            assertFalse(differentRows(forward, activation, 0, 150), "No decoration at A");
            assertTrue(hasHorizontalCap(reverse, plain, 150, 60, 90));
            assertFalse(differentRows(reverse, plain, 150, 300), "No decoration at B");
            assertFalse(hasHorizontalCap(activation, plain, 150, 210, 240), "Activation keeps an arrowhead");
        });
    }

    @Test
    void curvedInhibitionAndSelfInhibitionAlsoReplaceTheArrowhead() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            GeneGraph.Edge parallel = new GeneGraph.Edge("other", "a", "b", "binds", false);
            BufferedImage curvedArrow = draw(parallel, new GeneGraph.Edge("1", "b", "a", "activates", true));
            BufferedImage curvedInhibition = draw(parallel, new GeneGraph.Edge("1", "b", "a", "inhibits", true));
            assertTrue(differentRows(curvedArrow, curvedInhibition, 40, 100), "Curved edge changes at target A");
            assertEquals(2, crossings(curvedInhibition, false), "Both curved paths remain visible");

            BufferedImage loopArrow = draw(new GeneGraph.Edge("1", "a", "a", "activates", true));
            BufferedImage loopInhibition = draw(new GeneGraph.Edge("1", "a", "a", "inhibits", true));
            assertTrue(differentRows(loopArrow, loopInhibition, 28, 60), "Inhibition changes the loop terminal");
        });
    }

    @Test
    void relationshipListAndDetailsIdentifyOnlyDirectedInhibition() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            GeneGraphView view = new GeneGraphView();
            List<GeneGraph.Node> nodes = List.of(new GeneGraph.Node("a", "A", ""),
                    new GeneGraph.Node("b", "B", ""));
            GeneGraph.Edge inhibitory = new GeneGraph.Edge("1", "a", "b", "inhibits", true);
            GeneGraph.Edge undirected = new GeneGraph.Edge("2", "a", "b", "inhibits", false);
            GeneGraph.Edge custom = new GeneGraph.Edge("3", "a", "b", "inhibition assay", true);
            view.showGraph(new GeneGraph("Test", "", false, nodes, List.of(inhibitory, undirected, custom)), "");

            JList<?> rows = (JList<?>) named(view, "graph.relationships");
            assertEquals("A ⊣ B (inhibits)", rows.getModel().getElementAt(0));
            assertEquals("A — B (inhibits)", rows.getModel().getElementAt(1));
            assertEquals("A → B (inhibition assay)", rows.getModel().getElementAt(2));
            ((JComboBox<?>) named(view, "graph.genes")).setSelectedIndex(2);
            assertTrue(((JTextArea) named(view, "graph.geneDetails")).getText().contains("A ⊣ B (inhibits)"));

            BufferedImage plain = draw(new GeneGraph.Edge("2", "a", "b", "binds", false));
            assertFalse(differentRows(plain, draw(undirected), 0, 300));
        });
    }

    // A flat cap adds a wide band across a single scanline; the two sloping
    // wings of an arrow add only a few pixels per row. Compare against the
    // same unmarked path to exclude the shaft, labels, and filled nodes.
    private boolean hasHorizontalCap(BufferedImage marked, BufferedImage plain,
                                     int centerX, int firstY, int lastY) {
        for (int y = firstY; y <= lastY; y++) {
            int added = 0;
            for (int x = centerX - 12; x <= centerX + 12; x++) {
                int original = plain.getRGB(x, y) & 255;
                int current = marked.getRGB(x, y) & 255;
                if (original - current > 60) {
                    added++;
                }
            }
            if (added >= 8) {
                return true;
            }
        }
        return false;
    }

    @Test
    void selfInteractionsHaveSeparateOutlines() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            GeneGraph.Edge first = new GeneGraph.Edge("1", "a", "a", "activates", true);
            GeneGraph.Edge second = new GeneGraph.Edge("2", "a", "a", "binds", true);
            assertEquals(1, crossings(draw(first), true));
            assertEquals(2, crossings(draw(first, second), true));
        });
    }

    private BufferedImage draw(GeneGraph.Edge... edges) {
        GeneGraphView view = new GeneGraphView();
        view.showGraph(new GeneGraph("Test", "", false, List.of(new GeneGraph.Node("a", "A", ""),
                new GeneGraph.Node("b", "B", "")), List.of(edges)), "");
        return render(diagram(view));
    }

    private static JComponent diagram(GeneGraphView view) {
        BorderLayout layout = (BorderLayout) view.getLayout();
        JScrollPane scroll = (JScrollPane) layout.getLayoutComponent(BorderLayout.CENTER);
        return (JComponent) scroll.getViewport().getView();
    }

    private BufferedImage render(JComponent diagram) {
        diagram.setSize(300, 300);
        diagram.setBackground(Color.WHITE);
        diagram.setForeground(Color.BLACK);
        BufferedImage image = new BufferedImage(300, 300, BufferedImage.TYPE_INT_RGB);
        Graphics2D pen = image.createGraphics();
        diagram.paint(pen);
        pen.dispose();
        return image;
    }

    private int crossings(BufferedImage image, boolean aboveTopGene) {
        int count = 0;
        boolean wasPainted = false;
        // Self-interactions cross the centre column above the top node (y = 60).
        int length = aboveTopGene ? 50 : image.getWidth();
        for (int i = 0; i < length; i++) {
            int rgb = aboveTopGene ? image.getRGB(150, i) : image.getRGB(i, 150);
            boolean painted = rgb != Color.WHITE.getRGB();
            if (painted && !wasPainted) {
                count++;
            }
            wasPainted = painted;
        }
        return count;
    }

    private boolean differentRows(BufferedImage first, BufferedImage second, int start, int end) {
        for (int y = start; y < end; y++) {
            for (int x = 0; x < first.getWidth(); x++) {
                if (first.getRGB(x, y) != second.getRGB(x, y)) {
                    return true;
                }
            }
        }
        return false;
    }
}
