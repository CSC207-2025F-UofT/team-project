package data_visualizer_app.use_case.data_to_visualization;

/**
 * Which columns the user wants on the x-axis and y-axis.
 */
public class DataToVisualizationInputData {
    private final String xColumn;
    private final String yColumn;

    public DataToVisualizationInputData(String xColumn, String yColumn) {
        this.xColumn = xColumn;
        this.yColumn = yColumn;
    }

    public String getXColumn() {
        return xColumn;
    }

    public String getYColumn() {
        return yColumn;
    }
}
