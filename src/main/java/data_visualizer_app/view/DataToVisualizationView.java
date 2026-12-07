package data_visualizer_app.view;

import data_visualizer_app.interface_adapter.ViewManagerModel;
import data_visualizer_app.interface_adapter.data_to_visualization.DataToVisualizationController;
import data_visualizer_app.interface_adapter.data_to_visualization.DataToVisualizationState;
import data_visualizer_app.interface_adapter.data_to_visualization.DataToVisualizationViewModel;
import data_visualizer_app.interface_adapter.data_to_visualization.DataToVisualizationViewModelListener;

import data_visualizer_app.interface_adapter.export.SaveDataController;
import data_visualizer_app.interface_adapter.export.SaveDataViewModel;
import data_visualizer_app.interface_adapter.room.RoomController;
import data_visualizer_app.interface_adapter.room.RoomState;
import data_visualizer_app.interface_adapter.room.RoomViewModel;
import data_visualizer_app.interface_adapter.room.RoomViewModelListener;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.util.List;

public class DataToVisualizationView extends JPanel implements DataToVisualizationViewModelListener,
                                                               RoomViewModelListener
{

    private static final double MARKER_SIZE = 8.0;

    private final DataToVisualizationViewModel viewModel;
    private RoomViewModel roomViewModel;
    private DataToVisualizationController controller;
    private RoomController roomController;

    private ViewManagerModel viewManagerModel;
    private SaveDataController saveDataController;
    private data_visualizer_app.data_access.InMemoryWorkingSetDataAccessObject workingSetDAO;

    /** The current data prepared for export. */
    private data_visualizer_app.use_case.export.ExportData currentExportData;

    // Which columns to plot, and the buttons that act on the chart.
    private final JTextField xColumnField = new JTextField(10);
    private final JTextField yColumnField = new JTextField(10);
    private final JTextField categoryColumnField = new JTextField(10);
    private final JButton compileButton = new JButton("Compile");
    private final JButton customizeButton = new JButton("Customize colours");
    private final JButton exportButton = new JButton("Export");
    private final JButton filterButton = new JButton("Filter data");
    private final JLabel columnsLabel = new JLabel(" ");

    // Room components
    private final JTextField roomCodeField = new JTextField(10);
    private final JButton joinUpdateRoomBtn = new JButton("Join Room");
    private final JButton leaveRoomBtn = new JButton("Leave Room");

    private JFreeChart chart;

    // The Swing component that displays a JFreeChart.
    private final ChartPanel chartPanel = new ChartPanel(null);
    private final JLabel errorLabel = new JLabel(" ");

    public DataToVisualizationView(DataToVisualizationViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        setLayout(new BorderLayout());

        final JPanel inputs = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputs.add(new JLabel("X column:"));
        inputs.add(xColumnField);
        inputs.add(new JLabel("Y column:"));
        inputs.add(yColumnField);
        inputs.add(new JLabel("Colour by:"));
        inputs.add(categoryColumnField);
        inputs.add(compileButton);
        inputs.add(customizeButton);
        inputs.add(exportButton);
        inputs.add(filterButton);

        final JPanel roomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        roomPanel.add(new JLabel("Room code: "));

        this.roomCodeField.setEditable(true);
        roomPanel.add(this.roomCodeField);

        roomPanel.add(this.joinUpdateRoomBtn);

        this.leaveRoomBtn.setVisible(false);
        roomPanel.add(this.leaveRoomBtn);

        final JPanel topBar = new JPanel(new BorderLayout());
        topBar.add(inputs, BorderLayout.NORTH);
        topBar.add(roomPanel);
        topBar.add(columnsLabel, BorderLayout.SOUTH);
        columnsLabel.setBorder(BorderFactory.createEmptyBorder(0, 8, 4, 8));
        add(topBar, BorderLayout.NORTH);

        add(chartPanel, BorderLayout.CENTER);
        errorLabel.setForeground(Color.RED);
        add(errorLabel, BorderLayout.SOUTH);

        compileButton.addActionListener(e -> compile());
        customizeButton.addActionListener(e -> {
            if (controller != null) {
                controller.switchToCustomizeView();
            }
        });
        filterButton.addActionListener(e -> {
            if (controller != null) {
                controller.switchToFilterView();
            }
        });

        this.joinUpdateRoomBtn.addActionListener(e ->
        {
            if (this.roomController != null)
            {
                this.roomController.execute(
                        this.roomViewModel.getState().isInRoom(),
                        this.roomCodeField.getText(),
                        this.xColumnField.getText(),
                        this.yColumnField.getText());
            }
        });

        this.leaveRoomBtn.addActionListener(e ->
        {
            if (this.roomController != null)
            {
                this.roomController.executeLeaveRoom(this.roomViewModel.getState().getRoomCode());
            }
        });

        // Opens the export window with the current chart and data.
        exportButton.addActionListener(e -> {

            data_visualizer_app.entity.DataTable latestTable = null;
            if (this.workingSetDAO != null && this.workingSetDAO.getWorkingSet() != null) {
                latestTable = this.workingSetDAO.getWorkingSet().getData();
            }

            if (latestTable == null || latestTable.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "No data loaded yet! Please import data first.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            data_visualizer_app.use_case.export.ExportData latestExportData =
                    new data_visualizer_app.use_case.export.ExportData(latestTable);

            JFrame exportWindow = new JFrame("Export Data");
            exportWindow.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            exportWindow.setSize(600, 400);
            exportWindow.setLocationRelativeTo(this);

            ExportView exportView = new ExportView(sharedSaveDataViewModel);
            exportView.setController(this.saveDataController);

            // Pass the pure data container using the access interface.
            exportView.setExportData(latestExportData);

            // Get the current chart image.
            if (chartPanel.getChart() != null) {
                exportView.setChartImage(chartPanel.getChart().createBufferedImage(800, 600));
            }

            exportWindow.add(exportView);
            exportWindow.setVisible(true);
        });

        // Plot as soon as this screen is shown, so the user sees a chart without typing anything.
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                categoryColumnField.setText(viewModel.getState().getCategoryColumn());
                compile();
            }
        });
    }

    /**
     * Runs the use case with the columns typed in the text fields. Blank fields use the defaults.
     */
    private void compile() {
        if (controller == null) {
            errorLabel.setText("Graph is not connected yet.");
            return;
        }
        controller.execute(xColumnField.getText().trim(), yColumnField.getText().trim(),
                categoryColumnField.getText().trim());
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
        xColumnField.setText(state.getXLabel());
        yColumnField.setText(state.getYLabel());
        categoryColumnField.setText(state.getCategoryColumn());
        columnsLabel.setText("Columns: " + String.join(", ", state.getColumnNames()));
        drawScatterPlot();
    }

    @Override
    public void roomStateChanged()
    {
        final RoomState state = this.roomViewModel.getState();
        if (state.getErrorMsg() != null && !state.getErrorMsg().isEmpty())
        {
            JOptionPane.showMessageDialog(
                    this,
                    state.getErrorMsg(),
                    "Error: Joining / Updating Room",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!state.isInRoom())
        {
            this.drawRoomTrendLine(state.getRoomCode(), state.getTrendLine());
            this.roomCodeField.setEditable(true);
            this.leaveRoomBtn.setVisible(false);
            this.joinUpdateRoomBtn.setText("Join Room");

            JOptionPane.showMessageDialog(
                    this,
                    "Successfully left room: " + state.getRoomCode() + "!",
                    "Left Room: " + state.getRoomCode(),
                    JOptionPane.PLAIN_MESSAGE
            );
            return;
        }

        this.drawRoomTrendLine(state.getRoomCode(), state.getTrendLine());
        this.roomCodeField.setEditable(false);
        this.leaveRoomBtn.setVisible(true);

        if (this.joinUpdateRoomBtn.getText().equals("Sync Room"))
        {
            JOptionPane.showMessageDialog(
                    this,
                    "Successfully synced room: " + state.getRoomCode() +
                            "!\nLeave room by clicking \"Leave Room\"!",
                    "Synced Room: " + state.getRoomCode(),
                    JOptionPane.PLAIN_MESSAGE
            );
            return;
        }

        this.joinUpdateRoomBtn.setText("Sync Room");
        JOptionPane.showMessageDialog(
                this,
                "Successfully joined room: " + state.getRoomCode() + "!\nLeave room by clicking \"Leave Room\"!",
                "Joined Room: " + state.getRoomCode(),
                JOptionPane.PLAIN_MESSAGE
        );
    }

    /**
     * Builds a scatter plot from the series in the view model's state and shows it in the chart panel.
     * Each series is one category, drawn in its chosen colour and shape.
     */
    public void drawScatterPlot() {
        final DataToVisualizationState state = viewModel.getState();
        final XYSeriesCollection dataset = new XYSeriesCollection();

        for (int i = 0; i < state.getSeriesNames().size(); i++) {
            final XYSeries series = new XYSeries(state.getSeriesNames().get(i));
            for (List<Double> point : state.getSeriesPoints().get(i)) {
                if (point.size() < 2) {
                    continue; // skip anything that isn't an (x, y) pair
                }
                series.add(point.get(0), point.get(1));
            }
            dataset.addSeries(series);
        }

        this.chart = ChartFactory.createScatterPlot(
                "Scatter Plot",            // title
                state.getXLabel(),         // x-axis label
                state.getYLabel(),         // y-axis label
                dataset,
                PlotOrientation.VERTICAL,
                true,                      // show legend
                true,                      // show tooltips
                false                      // no URLs
        );

        final XYItemRenderer renderer = this.chart.getXYPlot().getRenderer();
        for (int i = 0; i < state.getSeriesNames().size(); i++) {
            final String colourHex = state.getSeriesColours().get(i);
            if (colourHex != null) {
                renderer.setSeriesPaint(i, Color.decode(colourHex));
            }
            final Shape shape = toShape(state.getSeriesShapes().get(i));
            if (shape != null) {
                renderer.setSeriesShape(i, shape);
            }
        }

        chartPanel.setChart(chart);
    }

    /**
     * Draw a trend line from the room roomCode with the coefficients in trendLine
     * @param roomCode The room code the user is currently in
     * @param trendLine The coefficients of the trend line
     */
    private void drawRoomTrendLine(String roomCode, List<Double> trendLine)
    {
        if (this.chart == null)
        {
            return;
        }

        final XYPlot plot = this.chart.getXYPlot();

        if (trendLine == null || trendLine.isEmpty())
        {
            plot.setDataset(1, null);
            plot.setRenderer(1, null);
            return;
        }

        final XYDataset scatterDataset = plot.getDataset(0);
        double minX = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;

        for (int s = 0; s < scatterDataset.getSeriesCount(); s++)
        {
            for (int item = 0; item < scatterDataset.getItemCount(s); item++)
            {
                final double x = scatterDataset.getXValue(s, item);
                if (x < minX)
                {
                    minX = x;
                }

                if (x > maxX)
                {
                    maxX = x;
                }
            }
        }

        // Sample points across the visible X-axis range (works for lines and curves!)
        final XYSeries trendSeries = new XYSeries("Room Trendline - " + roomCode);
        final int steps = 100;
        final double stepSize = (maxX - minX) / steps;

        for (int i = 0; i <= steps; i++)
        {
            final double x = minX + (i * stepSize);
            double y = 0D;
            for (int p = 0; p < trendLine.size(); p++)
            {
                y += trendLine.get(p) * Math.pow(x, p);
            }
            trendSeries.add(x, y);
        }

        final XYSeriesCollection trendDataset = new XYSeriesCollection(trendSeries);
        final XYLineAndShapeRenderer lineRenderer = new XYLineAndShapeRenderer(true, false);
        lineRenderer.setSeriesPaint(0, Color.DARK_GRAY);
        lineRenderer.setSeriesStroke(0, new BasicStroke(2.0f));

        plot.setDataset(1, trendDataset);
        plot.setRenderer(1, lineRenderer);
    }

    /**
     * Turns a shape name from the state into a drawable shape, or null to keep the chart's default.
     */
    private static Shape toShape(String shapeName) {
        if (shapeName == null) {
            return null;
        }
        final double half = MARKER_SIZE / 2;
        switch (shapeName) {
            case "CIRCLE":
                return new Ellipse2D.Double(-half, -half, MARKER_SIZE, MARKER_SIZE);
            case "SQUARE":
                return new Rectangle2D.Double(-half, -half, MARKER_SIZE, MARKER_SIZE);
            case "TRIANGLE":
                return new Polygon(new int[]{0, (int) half, (int) -half},
                        new int[]{(int) -half, (int) half, (int) half}, 3);
            case "DIAMOND":
                return new Polygon(new int[]{0, (int) half, 0, (int) -half},
                        new int[]{(int) -half, 0, (int) half, 0}, 4);
            default:
                return null;
        }
    }

    public void setController(DataToVisualizationController controller) {
        this.controller = controller;
    }

    public void setViewManagerModel(ViewManagerModel viewManagerModel) {
        this.viewManagerModel = viewManagerModel;
    }

    /**
     * Sets the controller for the export use case.
     *
     * @param saveDataController the export controller
     */
    public void setSaveDataController(SaveDataController saveDataController) {
        this.saveDataController = saveDataController;
    }

    private SaveDataViewModel sharedSaveDataViewModel;

    /**
     * Sets the shared view model for export.
     *
     * @param sharedSaveDataViewModel the shared view model
     */
    public void setSaveDataViewModel(SaveDataViewModel sharedSaveDataViewModel) {
        this.sharedSaveDataViewModel = sharedSaveDataViewModel;
    }

    /**
     * Sets the data to be exported.
     *
     * @param exportData the current data container
     */
    public void setExportData(data_visualizer_app.use_case.export
                                      .ExportData exportData) {
        this.currentExportData = exportData;
    }

    public void setRoomController(RoomController controller)
    {
        this.roomController = controller;
    }

    public void setRoomViewModel(RoomViewModel roomViewModel)
    {
        this.roomViewModel = roomViewModel;
        if (this.roomViewModel != null)
        {
            this.roomViewModel.addListener(this);
        }
    }
    public void setWorkingSetDataAccessObject(data_visualizer_app.data_access.InMemoryWorkingSetDataAccessObject workingSetDAO) {
        this.workingSetDAO = workingSetDAO;
    }
}
