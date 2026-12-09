package view.shared_components;

import interface_adapter.diet_history.DietHistoryViewModel.DailyChartData;
import interface_adapter.diet_history.DietHistoryViewModel.Nutrient;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Displays planned and actual daily nutrition as grouped bar charts.
 */
public final class NutritionBarChartPanel extends JPanel {

    private static final Color PLANNED_COLOR = new Color(148, 163, 184);
    private static final Color ACTUAL_COLOR = new Color(49, 130, 206);
    private static final Color GRID_COLOR = new Color(225, 230, 235);
    private static final Color TEXT_COLOR = new Color(55, 65, 81);

    private static final DateTimeFormatter DAY_FORMAT =
            DateTimeFormatter.ofPattern("EEE", Locale.US);

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("M/d", Locale.US);

    private static final int GRID_INTERVALS = 5;

    private List<DailyChartData> records = List.of();
    private Nutrient nutrient = Nutrient.CALORIES;

    /**
     * Creates a new nutrition bar chart panel instance.
     */
    public NutritionBarChartPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(800, 380));
        setMinimumSize(new Dimension(400, 260));
    }

    /**
     * Replaces the weekly chart data.
     */
    public void setChartData(List<DailyChartData> records) {
        this.records = List.copyOf(records);
        repaint();
    }

    /**
     * Changes the nutrient displayed without reloading the repository.
     */
    public void setNutrient(Nutrient nutrient) {
        this.nutrient = Objects.requireNonNull(nutrient);
        repaint();
    }

    /**
     * Renders the weekly nutritional comparison chart.
     *
     * @param graphics the graphics context used for rendering
     */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();

        try {
            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));

            int left = 65;
            int right = getWidth() - 30;
            int top = 35;
            int bottom = getHeight() - 90;

            int chartWidth = right - left;
            int chartHeight = bottom - top;

            if (chartWidth <= 0 || chartHeight <= 0) {
                return;
            }

            double maximum = calculateAxisMaximum();

            drawGrid(g, left, right, top, bottom, maximum);

            if (!records.isEmpty()) {
                drawDailyBars(
                        g, left, bottom,
                        chartWidth, chartHeight, maximum);
            }

            if (!hasNutritionData()) {
                g.setColor(TEXT_COLOR);
                drawCentered(
                        g,
                        "No nutritional records available for this week.",
                        (left + right) / 2,
                        (top + bottom) / 2);
            }

            drawLegend(g, getWidth() / 2, getHeight() - 20);

        } finally {
            g.dispose();
        }
    }

    /**
     * Calculates a readable axis maximum from the selected nutrient.
     */
    private double calculateAxisMaximum() {

        double maximum = 0;

        for (DailyChartData record : records) {
            Double planned = record.getPlannedValue(nutrient);
            Double actual = record.getActualValue(nutrient);

            if (planned != null) {
                maximum = Math.max(maximum, planned);
            }

            if (actual != null) {
                maximum = Math.max(maximum, actual);
            }
        }

        // Default scales for weeks without positive nutrition values.
        if (maximum <= 0) {
            switch (nutrient) {
                case CALORIES:
                    return 3000;
                case PROTEIN:
                    return 250;
                case CARBS:
                    return 400;
                case FAT:
                    return 150;
                default:
                    return 100;
            }
        }

        // Leave additional space above the tallest bar.
        double target = maximum * 1.10;

        // Round the axis to readable intervals.
        double step = nutrient == Nutrient.CALORIES ? 100 : 10;

        return Math.ceil(target / (step * GRID_INTERVALS))
                * step * GRID_INTERVALS;
    }

    /**
     * Draws the chart axes, grid lines, and scale labels.
     *
     * @param g the graphics context
     * @param left the left
     * @param right the right
     * @param top the top
     * @param bottom the bottom
     * @param maximum the maximum
     */
    private void drawGrid(
            Graphics2D g,
            int left,
            int right,
            int top,
            int bottom,
            double maximum) {

        int height = bottom - top;

        g.setColor(TEXT_COLOR);
        g.drawString(nutrient.getUnit(), left, top - 12);

        for (int i = 0; i <= GRID_INTERVALS; i++) {

            int y = bottom - i * height / GRID_INTERVALS;

            double value = maximum * i / GRID_INTERVALS;

            g.setColor(GRID_COLOR);
            g.drawLine(left, y, right, y);

            String label = String.format(Locale.US, "%,.0f", value);

            g.setColor(TEXT_COLOR);

            FontMetrics metrics = g.getFontMetrics();

            g.drawString(
                    label,
                    left - metrics.stringWidth(label) - 10,
                    y + 4);
        }

        g.setColor(TEXT_COLOR);
        g.drawLine(left, top, left, bottom);
        g.drawLine(left, bottom, right, bottom);
    }

    /**
     * Draws the planned and actual nutritional bars for each date.
     *
     * @param g the graphics context
     * @param left the left
     * @param bottom the bottom
     * @param chartWidth the chart width
     * @param chartHeight the chart height
     * @param maximum the maximum
     */
    private void drawDailyBars(
            Graphics2D g,
            int left,
            int bottom,
            int chartWidth,
            int chartHeight,
            double maximum) {

        double groupWidth = chartWidth / 7.0;

        int barWidth = Math.max(
                1, Math.min(42, (int) (groupWidth * 0.30)));

        for (int i = 0; i < records.size(); i++) {

            DailyChartData record = records.get(i);

            int center = left
                    + (int) ((i + 0.5) * groupWidth);

            Double planned = record.getPlannedValue(nutrient);
            Double actual = record.getActualValue(nutrient);

            drawBar(
                    g, planned,
                    center - barWidth - 2,
                    bottom, barWidth, chartHeight,
                    maximum, PLANNED_COLOR);

            drawBar(
                    g, actual,
                    center + 2,
                    bottom, barWidth, chartHeight,
                    maximum, ACTUAL_COLOR);

            g.setColor(TEXT_COLOR);

            drawCentered(
                    g,
                    record.getDate().format(DAY_FORMAT),
                    center,
                    bottom + 22);

            drawCentered(
                    g,
                    record.getDate().format(DATE_FORMAT),
                    center,
                    bottom + 39);
        }
    }

    /**
     * Draws a nutritional bar using the selected chart scale.
     *
     * @param g the graphics context
     * @param value the value
     * @param x the x
     * @param bottom the bottom
     * @param width the width
     * @param chartHeight the chart height
     * @param maximum the maximum
     * @param color the color
     */
    private void drawBar(
            Graphics2D g,
            Double value,
            int x,
            int bottom,
            int width,
            int chartHeight,
            double maximum,
            Color color) {

        if (value == null || value <= 0) {
            return;
        }

        int height = Math.max(
                1,
                (int) Math.round(value / maximum * chartHeight));

        height = Math.min(height, chartHeight);

        g.setColor(color);

        g.fillRect(x, bottom - height, width, height);
    }

    /**
     * Checks whether the chart contains any available daily records.
     *
     * @return whether the condition is satisfied
     */
    private boolean hasNutritionData() {

        for (DailyChartData record : records) {
            if (record.hasPlannedData() || record.hasActualData()) {
                return true;
            }
        }

        return false;
    }

    /**
     * Draws the legend identifying planned and actual nutritional values.
     *
     * @param g the graphics context
     * @param center the center
     * @param y the y
     */
    private void drawLegend(Graphics2D g, int center, int y) {

        int plannedX = center - 95;
        int actualX = center + 15;

        g.setColor(PLANNED_COLOR);
        g.fillRect(plannedX, y - 10, 13, 13);

        g.setColor(TEXT_COLOR);
        g.drawString("Planned", plannedX + 20, y + 1);

        g.setColor(ACTUAL_COLOR);
        g.fillRect(actualX, y - 10, 13, 13);

        g.setColor(TEXT_COLOR);
        g.drawString("Actual", actualX + 20, y + 1);
    }

    /**
     * Draws text horizontally centered at the specified position.
     *
     * @param g the graphics context
     * @param text the text
     * @param center the center
     * @param y the y
     */
    private void drawCentered(
            Graphics2D g,
            String text,
            int center,
            int y) {

        int width = g.getFontMetrics().stringWidth(text);

        g.drawString(text, center - width / 2, y);
    }
}
