package data_visualizer_app.view;

import data_visualizer_app.interface_adapter.data_to_visualisation.DataToVisualisationController;
import data_visualizer_app.interface_adapter.data_to_visualisation.DataToVisualizationState;
import data_visualizer_app.interface_adapter.data_to_visualisation.DataToVisualizationViewModel;
import data_visualizer_app.interface_adapter.data_to_visualisation.DataToVisualizationViewModelListener;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class DataToVisualizationView extends JPanel implements DataToVisualizationViewModelListener {

    private final DataToVisualizationViewModel viewModel;
    private DataToVisualisationController controller;

    // Which columns to plot, and the button that plots them.
    private final JTextField xColumnField = new JTextField(12);
    private final JTextField yColumnField = new JTextField(12);
    private final JButton compileButton = new JButton("Compile");

    // The Swing component that displays a JFreeChart.
    private final ChartPanel chartPanel = new ChartPanel(null);
    private final JLabel errorLabel = new JLabel(" ");

    public DataToVisualizationView(DataToVisualizationViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        setLayout(new BorderLayout());

        final JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.add(new JLabel("X column:"));
        topBar.add(xColumnField);
        topBar.add(new JLabel("Y column:"));
        topBar.add(yColumnField);
        topBar.add(compileButton);
        add(topBar, BorderLayout.NORTH);

        add(chartPanel, BorderLayout.CENTER);
        errorLabel.setForeground(Color.RED);
        add(errorLabel, BorderLayout.SOUTH);

        compileButton.addActionListener(e -> compile());
    }

    /**
     * Runs the use case with the columns typed in the text fields.
     */
    private void compile() {
        if (controller == null) {
            errorLabel.setText("Graph is not connected yet.");
            return;
        }
        controller.execute(xColumnField.getText().trim(), yColumnField.getText().trim());
    }

    /**
     * Called by the view model after the presenter updates the state.
     */
    @Override
    public void stateChanged() {
        final DataToVisualizationState state = viewModel.getState();
        if (state.getErrorMessage() != null) {
            errorLabel.setText(state.getErrorMessage());
            return;
        }
        errorLabel.setText(" ");
        drawScatterPlot();
    }

    /**
     * Builds a scatter plot from the points in the view model's state and shows it in the chart panel.
     */
    public void drawScatterPlot() {
        final DataToVisualizationState state = viewModel.getState();
        XYSeries series = new XYSeries("Data");

        for (List<Double> point : state.getPoints()) {
            if (point.size() < 2) {
                continue; // skip anything that isn't an (x, y) pair
            }
            double x = point.get(0);
            double y = point.get(1);
            series.add(x, y);
        }

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(series);

        JFreeChart chart = ChartFactory.createScatterPlot(
                "Scatter Plot",            // title
                state.getXLabel(),         // x-axis label
                state.getYLabel(),         // y-axis label
                dataset,
                PlotOrientation.VERTICAL,
                true,                      // show legend
                true,                      // show tooltips
                false                      // no URLs
        );

        chartPanel.setChart(chart);
    }

    public void setController(DataToVisualisationController controller) {
        this.controller = controller;
    }
}
