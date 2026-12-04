package data_visualizer_app.use_case.data_to_visualization;

import java.util.List;

/**
 * The points to plot, as plain data. Each point is a list of two values: [x, y].
 */
public class DataToVisualizationOutputData {
    private final String xLabel;
    private final String yLabel;
    private final List<List<Double>> points;

    public DataToVisualizationOutputData(String xLabel, String yLabel, List<List<Double>> points) {
        this.xLabel = xLabel;
        this.yLabel = yLabel;
        this.points = points;
    }

    public String getXLabel() {
        return xLabel;
    }

    public String getYLabel() {
        return yLabel;
    }

    public List<List<Double>> getPoints() {
        return points;
    }
}
