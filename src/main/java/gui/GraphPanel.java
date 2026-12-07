package gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * A Swing panel for displaying graphs containing one or more data lines.
 * Each line consists of corresponding X and Y coordinates and is assigned a unique color.
 * Multiple lines can be displayed on the same graph, with their names shown in a legend.
 * Lines can be updated with new coordinate data without creating a new graph.
 * The graph includes a title, axis labels, and grid lines.
 * Both axes start at zero, with upper bounds determined by the largest coordinates across all lines.
 */
public class GraphPanel extends JPanel {

    private final String title;
    private final String xAxisTitle;
    private final String yAxisTitle;
    private final int gridLines;

    private final List<Line> lines = new ArrayList<>();
    private int lineCount = 0;

    /**
     * Creates a graph with specified title, axis labels, and grid density.
     *
     * @param title the title displayed above the graph
     * @param xAxisTitle the label displayed along the X axis
     * @param yAxisTitle the label displayed along the Y axis
     * @param gridLines the number of grid intervals on each axis; must be a positive integer
     */
    public GraphPanel(String title, String xAxisTitle, String yAxisTitle, int gridLines) {
        this.title = title;
        this.xAxisTitle = xAxisTitle;
        this.yAxisTitle = yAxisTitle;
        this.gridLines = gridLines;

        setPreferredSize(new Dimension(700, 350));
        setMinimumSize(new Dimension(300, 200));
        setBackground(Color.WHITE);
    }

    /**
     * Creates a graph with specified title and axis labels using a default grid density
     * of four grid intervals on each axis.
     *
     * @param title the title displayed above the graph
     * @param xAxisTitle the label displayed along the X axis
     * @param yAxisTitle the label displayed along the Y axis
     */
    public GraphPanel(String title, String xAxisTitle, String yAxisTitle) {
        this(title, xAxisTitle, yAxisTitle, 4);
    }

    /**
     * Creates a graph with specified title and no axis labels using a default grid density
     * of four grid intervals on each axis.
     *
     * @param title the title displayed above the graph
     */
    public GraphPanel(String title) {
        this(title, "", "", 4);
    }

    /**
     * Adds a new data line to the graph, with a randomly assigned color.
     *
     * @param name the name displayed in the graph's legend. A default name is generated if empty
     * @param xpoints the X coordinates of the data points. Must be non-empty and equal in size to {@code ypoints}
     * @param ypoints the Y coordinates of the data points. Must be non-empty and equal in size to {@code xpoints}
     * @return a reference to the created line, which can be used to update its data
     */
    public Line addLine(String name, double[] xpoints, double[] ypoints) {
        int number = ++lineCount;
        if (name.isEmpty()) {
            name = "Line " + number;
        }

        // pseudo-random color
        Color color = Color.getHSBColor((number * 0.67f) % 1, 0.75f, 0.85f);

        Line line = new Line(name, color, xpoints.clone(), ypoints.clone());

        // on edt
        SwingUtilities.invokeLater(() -> {
            lines.add(line);
            repaint();
        });

        return line;
    }

    /**
     * Adds a new data line to the graph, with a randomly assigned color and automatically generated name.
     * Equivalent to calling {@link #addLine(String, double[], double[])} with an empty name.
     *
     * @param xpoints the X coordinates of the data points. Must be non-empty and equal in size to {@code ypoints}
     * @param ypoints the Y coordinates of the data points. Must be non-empty and equal in size to {@code xpoints}
     * @return a reference to the created line, which can be used to update its data
     */
    public Line addLine(double[] xpoints, double[] ypoints) {
        return addLine("", xpoints, ypoints);
    }

    /**
     * Represents a data line belonging to its enclosing GraphPanel.
     * Maintains its name and color and allows for coordinate data to be updated.
     */
    public class Line {

        private final String name;
        private final Color color;

        private double[] xpoints;
        private double[] ypoints;

        private Line(String name, Color color, double[] xpoints, double[] ypoints) {
            this.name = name;
            this.color = color;
            this.xpoints = xpoints;
            this.ypoints = ypoints;
        }

        /**
         * Replaces the line's coordinate data with new values and repaints the graph.
         *
         * @param xpoints the X coordinates of the data points. Must be non-empty and equal in size to {@code ypoints}
         * @param ypoints the Y coordinates of the data points. Must be non-empty and equal in size to {@code xpoints}
         */
        public void update(double[] xpoints, double[] ypoints) {
            double[] newX = xpoints.clone();
            double[] newY = ypoints.clone();

            // on edt
            SwingUtilities.invokeLater(() -> {
                this.xpoints = newX;
                this.ypoints = newY;
                repaint();
            });
        }
    }

    /**
     * {@inheritDoc}
     * Draws the graph title, legend, grid, axes, axis labels, and data lines.
     *
     * @param graphics the <code>Graphics</code> object to protect
     */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        ); // paints cleaner lines

        int width = getWidth();
        int height = getHeight();

        // Title
        if (!title.isEmpty()) {
            g.setFont(g.getFont().deriveFont(Font.BOLD, 14f));
            FontMetrics titleMetrics = g.getFontMetrics();

            g.setColor(Color.DARK_GRAY);
            g.drawString(title, (width - titleMetrics.stringWidth(title)) / 2, 22);
        }

        g.setFont(getFont());
        FontMetrics fm = g.getFontMetrics();

        // many numbers for positioning graph elements
        int left = 65;
        int right = width - 20;
        int bottom = height - 50;
        int top = 55 + drawLegend(g, left, right) * 20;
        int plotWidth = right - left;
        int plotHeight = bottom - top;

        if (plotWidth <= 0 || plotHeight <= 0) {
            g.dispose();
            return;
        }


        double minX = 0;
        double minY = 0;

        // get the upper bound
        double maxX = 0;
        double maxY = 0;

        for (Line line : lines) {
            for (int i = 0; i < line.xpoints.length; i++) {
                maxX = Math.max(maxX, line.xpoints[i]);
                maxY = Math.max(maxY, line.ypoints[i]);
            }
        }
        // padding
        maxY += (maxY - minY) * 0.05;

        // Grid
        for (int i = 0; i <= gridLines; i++) {
            int x = left + i * plotWidth / gridLines;
            int y = bottom - i * plotHeight / gridLines;

            g.setColor(new Color(225, 225, 225));
            g.drawLine(x, top, x, bottom);
            g.drawLine(left, y, right, y);

            g.setColor(Color.DARK_GRAY);
            String xLabel = String.format("%.2f", minX + i * (maxX - minX) / gridLines);
            String yLabel = String.format("%.2f", minY + i * (maxY - minY) / gridLines);
            g.drawString(xLabel, x - fm.stringWidth(xLabel) / 2, bottom + 18);
            g.drawString(yLabel, left - fm.stringWidth(yLabel) - 8, y + 4);
        }

        // Axes
        g.setColor(Color.DARK_GRAY);
        g.drawLine(left, top, left, bottom);
        g.drawLine(left, bottom, right, bottom);

        if (!xAxisTitle.isEmpty()) {
            g.drawString(xAxisTitle, width / 2, height - 10);
        }

        if (!yAxisTitle.isEmpty()) {
            g.rotate(-Math.PI / 2);
            g.drawString(yAxisTitle, -height / 2, 15);
            g.rotate(Math.PI / 2);
        }

        // Lines
        g.clipRect(left, top, plotWidth, plotHeight);

        for (Line line : lines) {
            g.setColor(line.color);
            g.setStroke(new BasicStroke(2));

            // (x1, y1) to (x2, y2)
            for (int i = 1; i < line.xpoints.length; i++) {
                int x1 = left + (int) ((line.xpoints[i - 1] - minX) / (maxX - minX) * plotWidth);
                int y1 = bottom - (int) ((line.ypoints[i - 1] - minY) / (maxY - minY) * plotHeight);

                int x2 = left + (int) ((line.xpoints[i] - minX) / (maxX - minX) * plotWidth);
                int y2 = bottom - (int) ((line.ypoints[i] - minY) / (maxY - minY) * plotHeight);

                g.drawLine(x1, y1, x2, y2);
            }

            // edge case: point (x, y)
            if (line.xpoints.length == 1) {
                int x = left + (int) ((line.xpoints[0] - minX) / (maxX - minX) * plotWidth);
                int y = bottom - (int) ((line.ypoints[0] - minY) / (maxY - minY) * plotHeight);

                g.fillOval(x - 3, y - 3, 6, 6);
            }
        }

        g.dispose();
    }

    private int drawLegend(Graphics2D g, int left, int right) {
        if (lines.isEmpty()) {
            return 0;
        }

        FontMetrics fm = g.getFontMetrics();

        int x = left;
        int y = 45;
        int rows = 1;

        for (Line line : lines) {
            int itemWidth = fm.stringWidth(line.name) + 30;

            // wrap legend
            if (x > left && x + itemWidth > right) {
                x = left;
                y += 20;
                rows++;
            }

            g.setColor(line.color);
            g.drawLine(x, y - 4, x + 14, y - 4);

            g.setColor(Color.DARK_GRAY);
            g.drawString(line.name, x + 19, y);

            x += itemWidth;
        }

        return rows;
    }
}
