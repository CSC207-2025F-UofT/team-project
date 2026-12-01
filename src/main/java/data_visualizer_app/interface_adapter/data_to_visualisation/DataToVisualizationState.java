package data_visualizer_app.interface_adapter.data_to_visualisation;

import java.util.ArrayList;
import java.util.List;

/**
 * What the graph view currently shows.
 */
public class DataToVisualizationState {
    private String xLabel = "X";
    private String yLabel = "Y";
    private List<List<Double>> points = new ArrayList<>();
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

    public List<List<Double>> getPoints() {
        return points;
    }

    public void setPoints(List<List<Double>> points) {
        this.points = points;
    }

    /** Returns the error to show, or {@code null} if the last attempt succeeded. */
    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
