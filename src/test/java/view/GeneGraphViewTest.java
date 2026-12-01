package view;

import entity.GeneGraph;
import org.junit.jupiter.api.Test;

import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneGraphViewTest {
    @Test
    void refreshKeepsTheSelectedRelationshipWhenRowsMoveOrLabelsChange() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            GeneGraphView view = new GeneGraphView();
            List<GeneGraph.Node> nodes = List.of(new GeneGraph.Node("a", "A", ""));
            GeneGraph.Edge first = new GeneGraph.Edge("1", "a", "a", "First", false);
            GeneGraph.Edge second = new GeneGraph.Edge("2", "a", "a", "Second", false);
            view.showGraph(new GeneGraph("Graph", "", false, nodes, List.of(first, second)), "");
            BorderLayout layout = (BorderLayout) view.getLayout();
            JScrollPane scroll = (JScrollPane) layout.getLayoutComponent(BorderLayout.SOUTH);
            JList<?> rows = (JList<?>) scroll.getViewport().getView();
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
        BorderLayout layout = (BorderLayout) view.getLayout();
        JScrollPane scroll = (JScrollPane) layout.getLayoutComponent(BorderLayout.CENTER);
        JComponent diagram = (JComponent) scroll.getViewport().getView();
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
