package data_visualizer_app.view;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import java.awt.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DataToVisualizationView extends JPanel {

    // Placeholder for the data to plot. Each List is one point: [x, y].
    // Empty for now; later this comes from the view model's state.
    private Set<List<Float>> pointsHolder = new HashSet<>();

    // The Swing component that displays a JFreeChart.
    private final ChartPanel chartPanel = new ChartPanel(null);

    public DataToVisualizationView() {
        setLayout(new BorderLayout());
        add(chartPanel, BorderLayout.CENTER);
    }

    /**
     * Builds a scatter plot from pointsHolder and shows it in the chart panel.
     */
    public void drawScatterPlot() {
        XYSeries series = new XYSeries("Data");

        for (List<Float> point : pointsHolder) {
            if (point.size() < 2) {
                continue; // skip anything that isn't an (x, y) pair
            }
            float x = point.get(0);
            float y = point.get(1);
            series.add(x, y);
        }

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(series);

        JFreeChart chart = ChartFactory.createScatterPlot(
                "Scatter Plot",            // title
                "X",                       // x-axis label
                "Y",                       // y-axis label
                dataset,
                PlotOrientation.VERTICAL,
                true,                      // show legend
                true,                      // show tooltips
                false                      // no URLs
        );

        chartPanel.setChart(chart);
    }
}
