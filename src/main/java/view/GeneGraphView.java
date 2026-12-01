package view;

import entity.GeneGraph;
import interface_adapter.visualize_genes.VisualizeGenesPresenter;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;

/** A read-only diagram with a text row for every recorded relationship. */
public class GeneGraphView extends JPanel implements VisualizeGenesPresenter.View {
    private final JLabel status = new JLabel();
    private final DefaultListModel<String> rows = new DefaultListModel<>();
    private final Diagram diagram = new Diagram();
    private GeneGraph graph;

    public GeneGraphView() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        status.setName("graph.status");
        add(status, BorderLayout.NORTH);
        add(new JScrollPane(diagram), BorderLayout.CENTER);

        JList<String> relationships = new JList<>(rows);
        relationships.setName("graph.relationships");
        relationships.getAccessibleContext().setAccessibleName("Relationships");
        relationships.setVisibleRowCount(4);
        JScrollPane listPane = new JScrollPane(relationships);
        listPane.setBorder(BorderFactory.createTitledBorder("Relationships"));
        add(listPane, BorderLayout.SOUTH);
    }

    @Override
    public void showGraph(GeneGraph snapshot, String message) {
        graph = snapshot;
        rows.clear();
        Map<String, String> names = new HashMap<>();
        StringJoiner geneNames = new StringJoiner(", ");
        FontMetrics metrics = diagram.getFontMetrics(diagram.getFont());
        int widestLabel = 0;
        for (GeneGraph.Node node : graph.getNodes()) {
            names.put(node.getId(), node.getLabel());
            geneNames.add(node.getLabel());
            widestLabel = Math.max(widestLabel, metrics.stringWidth(node.getLabel()));
        }
        for (GeneGraph.Edge edge : graph.getEdges()) {
            String connector = edge.isDirected() ? " → " : " — ";
            rows.addElement(names.get(edge.getSourceId()) + connector + names.get(edge.getTargetId())
                    + " (" + edge.getLabel() + ")");
        }
        int diameter = Math.max(180, names.size() * 22);
        diagram.setPreferredSize(new Dimension(diameter + widestLabel + 48, diameter + 96));
        diagram.getAccessibleContext().setAccessibleName("Genes: " + geneNames);
        status.setText(message);
        diagram.revalidate();
        diagram.repaint();
    }

    @Override
    public void showError(String message) {
        graph = null;
        rows.clear();
        diagram.getAccessibleContext().setAccessibleName("Gene graph unavailable");
        diagram.setPreferredSize(null);
        status.setText(message);
        diagram.revalidate();
        diagram.repaint();
    }

    private final class Diagram extends JPanel {
        private static final int NODE_RADIUS = 7;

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
            int count = graph.getNodes().size();
            double radius = count == 1 ? 0 : Math.min(getHeight() / 2.0 - 42, Math.max(90, count * 11));
            Map<String, Point> positions = new HashMap<>();
            for (int i = 0; i < count; i++) {
                double angle = 2 * Math.PI * i / count - Math.PI / 2;
                positions.put(graph.getNodes().get(i).getId(), new Point(
                        getWidth() / 2 + (int) (radius * Math.cos(angle)),
                        getHeight() / 2 + (int) (radius * Math.sin(angle))));
            }
            for (GeneGraph.Edge edge : graph.getEdges()) {
                drawEdge(pen, positions.get(edge.getSourceId()), positions.get(edge.getTargetId()), edge.isDirected());
            }
            for (GeneGraph.Node node : graph.getNodes()) {
                Point p = positions.get(node.getId());
                pen.setColor(new Color(54, 118, 167));
                pen.fillOval(p.x - NODE_RADIUS, p.y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);
                pen.setColor(getForeground());
                int width = pen.getFontMetrics().stringWidth(node.getLabel());
                pen.drawString(node.getLabel(), p.x - width / 2, p.y + NODE_RADIUS + pen.getFontMetrics().getAscent());
            }
            pen.dispose();
        }

        private void drawEdge(Graphics2D pen, Point from, Point to, boolean directed) {
            double angle = Math.atan2(to.y - from.y, to.x - from.x);
            int x = to.x - (int) (NODE_RADIUS * Math.cos(angle));
            int y = to.y - (int) (NODE_RADIUS * Math.sin(angle));
            if (from.equals(to)) {
                pen.drawOval(to.x - 10, to.y - NODE_RADIUS - 20, 20, 20);
                x = to.x - 10;
                y = to.y - NODE_RADIUS - 10;
                angle = Math.PI / 2;
            } else {
                pen.drawLine(from.x, from.y, x, y);
            }
            if (directed) {
                for (double offset : new double[]{-Math.PI / 6, Math.PI / 6}) {
                    pen.drawLine(x, y, x - (int) (9 * Math.cos(angle + offset)),
                            y - (int) (9 * Math.sin(angle + offset)));
                }
            }
        }
    }
}
