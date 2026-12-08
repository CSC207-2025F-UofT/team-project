package view;

import entity.GeneGraph;
import interface_adapter.visualize_genes.VisualizeGenesPresenter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.awt.geom.QuadCurve2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * A read-only diagram with a text row for every recorded relationship.
 */
public class GeneGraphView extends JPanel implements VisualizeGenesPresenter.View {
    private static final Color HIGHLIGHT = new Color(202, 74, 15);
    private static final String ALL_GENES = "All genes";
    private final JComboBox<String> genes = new JComboBox<>(new String[] {ALL_GENES});
    private final JTextArea geneDetails = new JTextArea(3, 0);
    private final JScrollPane detailPane = new JScrollPane(geneDetails);
    private final JLabel status = new JLabel();
    private final DefaultListModel<String> rows = new DefaultListModel<>();
    private final JList<String> relationships = new JList<>(rows);
    private final Map<List<String>, List<GeneGraph.Edge>> edgeGroups = new LinkedHashMap<>();
    private final Diagram diagram = new Diagram();
    private GeneGraph graph;

    public GeneGraphView() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        status.setName("graph.status");
        JPanel header = new JPanel(new BorderLayout(6, 4));
        header.add(status, BorderLayout.NORTH);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEADING, 4, 0));
        JLabel geneLabel = new JLabel("Inspect gene");
        geneLabel.setLabelFor(genes);
        genes.setName("graph.genes");
        genes.setEnabled(false);
        genes.addActionListener(event -> showGeneDetails());
        controls.add(geneLabel);
        controls.add(genes);
        header.add(controls, BorderLayout.CENTER);
        geneDetails.setName("graph.geneDetails");
        geneDetails.getAccessibleContext().setAccessibleName("Selected gene details and connections");
        geneDetails.setEditable(false);
        geneDetails.setLineWrap(true);
        geneDetails.setWrapStyleWord(true);
        detailPane.setVisible(false);
        header.add(detailPane, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);
        add(new JScrollPane(diagram), BorderLayout.CENTER);

        relationships.addListSelectionListener(event -> diagram.repaint());
        relationships.setName("graph.relationships");
        relationships.getAccessibleContext().setAccessibleName("Relationships");
        relationships.setVisibleRowCount(4);
        JScrollPane listPane = new JScrollPane(relationships);
        listPane.setBorder(BorderFactory.createTitledBorder("Relationships"));
        add(listPane, BorderLayout.SOUTH);
    }

    @Override
    public void showGraph(GeneGraph snapshot, String message) {
        Set<String> selectedEdges = new HashSet<>();
        for (int index : relationships.getSelectedIndices()) {
            selectedEdges.add(graph.getEdges().get(index).getId());
        }
        GeneGraph.Node previousGene = selectedGene();
        graph = snapshot;
        rows.clear();
        edgeGroups.clear();
        Map<String, String> names = new HashMap<>();
        StringJoiner geneNames = new StringJoiner(", ");
        FontMetrics metrics = diagram.getFontMetrics(diagram.getFont());
        int widestLabel = 0;
        DefaultComboBoxModel<String> choices = new DefaultComboBoxModel<>();
        choices.addElement(ALL_GENES);
        for (GeneGraph.Node node : graph.getNodes()) {
            String choice = node.getLabel() + " (" + node.getId() + ")";
            choices.addElement(choice);
            if (previousGene != null && node.getId().equals(previousGene.getId())) {
                choices.setSelectedItem(choice);
            }
            names.put(node.getId(), node.getLabel());
            geneNames.add(node.getLabel());
            widestLabel = Math.max(widestLabel, metrics.stringWidth(node.getLabel()));
        }
        int extraSpace = 0;
        for (GeneGraph.Edge edge : graph.getEdges()) {
            String from = edge.getSourceId();
            String to = edge.getTargetId();
            List<String> pair = from.compareTo(to) <= 0 ? List.of(from, to) : List.of(to, from);
            List<GeneGraph.Edge> group = edgeGroups.computeIfAbsent(pair, ignored -> new ArrayList<>());
            group.add(edge);
            extraSpace = Math.max(extraSpace, 24 * (group.size() - 1));
            String connector = EndMarker.forEdge(edge).connector;
            rows.addElement(names.get(edge.getSourceId()) + connector + names.get(edge.getTargetId())
                    + " (" + edge.getLabel() + ")");
        }
        for (int index = 0; index < graph.getEdges().size(); index++) {
            if (selectedEdges.contains(graph.getEdges().get(index).getId())) {
                relationships.addSelectionInterval(index, index);
            }
        }
        genes.setModel(choices);
        genes.setEnabled(!graph.getNodes().isEmpty());
        showGeneDetails();
        int diameter = Math.max(180, names.size() * 22) + extraSpace;
        diagram.setPreferredSize(new Dimension(diameter + widestLabel + 48, diameter + 96));
        diagram.getAccessibleContext().setAccessibleName("Genes: " + geneNames);
        status.setText(message);
        diagram.revalidate();
        diagram.repaint();
    }

    @Override
    public void showError(String message) {
        graph = null;
        genes.setModel(new DefaultComboBoxModel<>(new String[] {ALL_GENES}));
        genes.setEnabled(false);
        showGeneDetails();
        rows.clear();
        edgeGroups.clear();
        diagram.getAccessibleContext().setAccessibleName("Gene graph unavailable");
        diagram.setPreferredSize(null);
        status.setText(message);
        diagram.revalidate();
        diagram.repaint();
    }

    private GeneGraph.Node selectedGene() {
        int index = genes.getSelectedIndex() - 1;
        return graph == null || index < 0 ? null : graph.getNodes().get(index);
    }

    private boolean connects(GeneGraph.Edge edge, GeneGraph.Node node) {
        return node != null && (edge.getSourceId().equals(node.getId()) || edge.getTargetId().equals(node.getId()));
    }

    private void showGeneDetails() {
        GeneGraph.Node node = selectedGene();
        StringJoiner details = new StringJoiner("\n");
        if (node != null) {
            details.add(node.getLabel() + " (" + node.getId() + ")");
            if (!node.getDescription().isEmpty()) {
                details.add(node.getDescription());
            }
            StringJoiner connections = new StringJoiner("\n");
            connections.setEmptyValue("No recorded relationships.");
            for (int i = 0; i < graph.getEdges().size(); i++) {
                if (connects(graph.getEdges().get(i), node)) {
                    connections.add(rows.get(i));
                }
            }
            details.add(connections.toString());
        }
        geneDetails.setText(details.toString());
        geneDetails.setCaretPosition(0);
        detailPane.setVisible(node != null);
        diagram.repaint();
    }

    private enum EndMarker {
        NONE(" — "), ARROW(" → "), INHIBITION(" ⊣ ");

        private final String connector;

        EndMarker(String connector) {
            this.connector = connector;
        }

        static EndMarker forEdge(GeneGraph.Edge edge) {
            if (!edge.isDirected()) {
                return NONE;
            }
            String label = edge.getLabel().strip();
            if ("inhibits".equalsIgnoreCase(label) || "inhibition".equalsIgnoreCase(label)) {
                return INHIBITION;
            }
            return ARROW;
        }
    }

    private final class Diagram extends JPanel {
        private static final int NODE_RADIUS = 7;
        private static final int BAR_HALF_WIDTH = 6;

        private Diagram() {
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent event) {
                    if (graph == null || event.getButton() != MouseEvent.BUTTON1) {
                        return;
                    }
                    Map<String, Point> positions = nodePositions();
                    for (int i = 0; i < graph.getNodes().size(); i++) {
                        Point position = positions.get(graph.getNodes().get(i).getId());
                        if (position.distance(event.getPoint()) <= NODE_RADIUS + 4) {
                            genes.setSelectedIndex(i + 1);
                            return;
                        }
                    }
                    genes.setSelectedIndex(0);
                }
            });
        }

        private Map<String, Point> nodePositions() {
            int count = graph.getNodes().size();
            double radius = count == 1 ? 0 : Math.min(getHeight() / 2.0 - 42, Math.max(90, count * 11));
            Map<String, Point> positions = new HashMap<>();
            for (int i = 0; i < count; i++) {
                double angle = 2 * Math.PI * i / count - Math.PI / 2;
                positions.put(graph.getNodes().get(i).getId(), new Point(
                        getWidth() / 2 + (int) (radius * Math.cos(angle)),
                        getHeight() / 2 + (int) (radius * Math.sin(angle))));
            }
            return positions;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (graph == null) {
                return;
            }
            if (graph.getNodes().isEmpty()) {
                graphics.drawString("No genes to display.", 12, 24);
                return;
            }
            Graphics2D pen = (Graphics2D) graphics.create();
            pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Map<String, Point> positions = nodePositions();
            GeneGraph.Node inspected = selectedGene();
            int selected = relationships.getSelectedIndex();
            GeneGraph.Edge highlighted = selected < 0 ? null : graph.getEdges().get(selected);
            for (List<GeneGraph.Edge> group : edgeGroups.values()) {
                for (int i = 0; i < group.size(); i++) {
                    GeneGraph.Edge edge = group.get(i);
                    pen.setColor(edge == highlighted || connects(edge, inspected) ? HIGHLIGHT : getForeground());
                    double bend = 36 * (i - (group.size() - 1) / 2.0);
                    // Measure offsets in the same direction even for an opposite-facing arrow.
                    if (edge.getSourceId().compareTo(edge.getTargetId()) > 0) {
                        bend = -bend;
                    }
                    drawEdge(pen, positions.get(edge.getSourceId()), positions.get(edge.getTargetId()),
                            EndMarker.forEdge(edge), bend, i);
                }
            }
            for (GeneGraph.Node node : graph.getNodes()) {
                Point p = positions.get(node.getId());
                pen.setColor(node == inspected ? HIGHLIGHT : new Color(54, 118, 167));
                pen.fillOval(p.x - NODE_RADIUS, p.y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);
                pen.setColor(getForeground());
                int width = pen.getFontMetrics().stringWidth(node.getLabel());
                pen.drawString(node.getLabel(), p.x - width / 2, p.y + NODE_RADIUS + pen.getFontMetrics().getAscent());
            }
            pen.dispose();
        }

        private void drawEdge(Graphics2D pen, Point from, Point to, EndMarker marker, double bend, int index) {
            double angle = Math.atan2(to.y - from.y, to.x - from.x);
            int x;
            int y;
            if (from.equals(to)) {
                int radius = 10 + 6 * index;
                int centerY = to.y - NODE_RADIUS - radius;
                if (marker == EndMarker.INHIBITION) {
                    // Leave the return end open so the bar terminates the loop.
                    pen.drawArc(to.x - radius, centerY - radius, 2 * radius, 2 * radius, 270, -315);
                    int diagonal = (int) Math.round(radius / Math.sqrt(2));
                    x = to.x + diagonal;
                    y = centerY + diagonal;
                    angle = 3 * Math.PI / 4;
                } else {
                    pen.drawOval(to.x - radius, centerY - radius, 2 * radius, 2 * radius);
                    x = to.x - radius;
                    y = centerY;
                    angle = Math.PI / 2;
                }
            } else {
                double cx = (from.x + to.x) / 2.0 - bend * Math.sin(angle);
                double cy = (from.y + to.y) / 2.0 + bend * Math.cos(angle);
                angle = Math.atan2(to.y - cy, to.x - cx);
                int clearance = marker == EndMarker.INHIBITION ? NODE_RADIUS + 3 : NODE_RADIUS;
                x = to.x - (int) (clearance * Math.cos(angle));
                y = to.y - (int) (clearance * Math.sin(angle));
                if (bend == 0) {
                    pen.drawLine(from.x, from.y, x, y);
                } else {
                    pen.draw(new QuadCurve2D.Double(from.x, from.y, cx, cy, x, y));
                }
            }
            if (marker == EndMarker.INHIBITION) {
                // The normal to the incoming tangent keeps the bar perpendicular on curves too.
                double dx = -BAR_HALF_WIDTH * Math.sin(angle);
                double dy = BAR_HALF_WIDTH * Math.cos(angle);
                pen.draw(new Line2D.Double(x - dx, y - dy, x + dx, y + dy));
            } else if (marker == EndMarker.ARROW) {
                for (double offset : new double[] {-Math.PI / 6, Math.PI / 6}) {
                    pen.drawLine(x, y, x - (int) (9 * Math.cos(angle + offset)),
                            y - (int) (9 * Math.sin(angle + offset)));
                }
            }
        }
    }
}
