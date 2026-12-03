package view.dashboard;

import java.awt.*;
import java.util.List;
import java.util.Map;

import javax.swing.*;

import interface_adapter.dashboard.DashboardStateCatalog;

/**
 * Render a line plot in Swing.
 */
public class LinePlotRenderer implements DashboardRenderer<DashboardStateCatalog.LinePlotState> {
    @Override
    public JComponent render(DashboardStateCatalog.LinePlotState state) {
        List<Integer> xVals = state.x_vals();
        List<Integer> yVals = state.y_vals();

        if (xVals.isEmpty() || yVals.isEmpty()) {
            throw new IllegalStateException("Provided x or y coordinate list is empty.");
        } else if (xVals.size() != yVals.size()) {
            throw new IllegalStateException("Provided x, y coordinate lists differ in length.");
        }

        return new JPanel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);

                Graphics2D g = (Graphics2D) graphics;
                g.setRenderingHints(Map.of(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON));
                g.setStroke(new BasicStroke(3));
                int padding = 80;
                int innerPadding = 20;
                int plotWidth = getWidth() - 2 * padding;
                int plotHeight = getHeight() - 2 * padding;

                // Axes
                g.setColor(Color.GRAY);
                g.drawLine(padding, padding, padding, padding + plotHeight);
                g.drawLine(padding, padding + plotHeight, padding + plotWidth, padding + plotHeight);

                // Points and lines
                g.setColor(Color.BLACK);
                double xMax = xVals.stream().max(Integer::compareTo).orElse(0);
                double yMax = yVals.stream().max(Integer::compareTo).orElse(0);

                for (int i = 0; i < xVals.size() - 1; i++) {
                    int x1 = innerPadding + (int) (padding + xVals.get(i) / xMax * (plotWidth - 2 * innerPadding));
                    int y1 = (int) (padding + plotHeight - yVals.get(i) / yMax * plotHeight);
                    int x2 = innerPadding
                        + (int) (padding + xVals.get(i + 1) / xMax * (plotWidth - 2 * innerPadding));
                    int y2 = (int) (padding + plotHeight - yVals.get(i + 1) / yMax * plotHeight);
                    g.drawLine(x1, y1, x2, y2);
                    g.drawOval(x1 - 3, y1 - 3, 6, 6);

                    // ticks on the axes
                    g.drawLine(x1, padding + plotHeight - 3, x1, padding + plotHeight + 3);
                    g.drawLine(padding - 3, y1, padding + 3, y1);

                    // draw labels
                    String xLab = state.dates().get(i);
                    String yLab = state.counts().get(i).toString();
                    g.drawString(xLab, x1 - 10, padding + plotHeight + 20);
                    g.drawString(yLab, padding / 2, y1);
                }
                // draw final
                int x1 = innerPadding + (int) (padding + xVals.getLast() / xMax * (plotWidth - 2 * innerPadding));
                int y1 = (int) (padding + plotHeight - yVals.getLast() / yMax * plotHeight);
                g.drawOval(x1 - 3, y1 - 3, 6, 6);
                g.drawLine(x1, padding + plotHeight - 3, x1, padding + plotHeight + 3);
                g.drawLine(padding - 3, y1, padding + 3, y1);
                String xLab = state.dates().getLast();
                String yLab = state.counts().getLast().toString();
                g.drawString(xLab, x1 - 10, padding + plotHeight + 20);
                g.drawString(yLab, padding / 2, y1);
            }
        };
    }
}
