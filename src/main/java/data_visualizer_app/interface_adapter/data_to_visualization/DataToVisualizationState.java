package data_visualizer_app.interface_adapter.data_to_visualization;

import java.util.ArrayList;
import java.util.List;

/**
 * What the graph view currently shows. Series are stored as parallel lists:
 * index i of each list describes the same group of points.
 */
public class DataToVisualizationState {
    private String xLabel = "";
    private String yLabel = "";
    private String categoryColumn = "";
    private List<String> columnNames = new ArrayList<>();
    private List<String> seriesNames = new ArrayList<>();
    private List<List<List<Double>>> seriesPoints = new ArrayList<>();
    private List<String> seriesColours = new ArrayList<>();
    private List<String> seriesShapes = new ArrayList<>();
    private String errorMessage;

    public String getXLabel() {
        return xLabel;
    }

    public void setXLabel(String xLabel) {
        this.xLabel = xLabel;
    }

    public String getYLabel() {
        return yLabel;
    }

    public void setYLabel(String yLabel) {
        this.yLabel = yLabel;
    }

    /** The column the points are coloured by, or "" for none. */
    public String getCategoryColumn() {
        return categoryColumn;
    }

    public void setCategoryColumn(String categoryColumn) {
        this.categoryColumn = categoryColumn == null ? "" : categoryColumn;
    }

    public List<String> getColumnNames() {
        return columnNames;
    }

    public void setColumnNames(List<String> columnNames) {
        this.columnNames = columnNames;
    }

    public List<String> getSeriesNames() {
        return seriesNames;
    }

    public List<List<List<Double>>> getSeriesPoints() {
        return seriesPoints;
    }

    /** Colour of each series as "#RRGGBB", or null to use the chart's default colour. */
    public List<String> getSeriesColours() {
        return seriesColours;
    }

    /** Shape of each series (e.g. "CIRCLE"), or null to use the chart's default shape. */
    public List<String> getSeriesShapes() {
        return seriesShapes;
    }

    public void clearSeries() {
        seriesNames = new ArrayList<>();
        seriesPoints = new ArrayList<>();
        seriesColours = new ArrayList<>();
        seriesShapes = new ArrayList<>();
    }

    public void addSeries(String name, List<List<Double>> points, String colourHex, String shapeName) {
        seriesNames.add(name);
        seriesPoints.add(points);
        seriesColours.add(colourHex);
        seriesShapes.add(shapeName);
    }

    /** Returns the error to show, or {@code null} if the last attempt succeeded. */
    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
