package use_case.free_draw;

import java.awt.geom.Point2D;
import java.util.List;

/**
 * Output Data for the Free Draw Use Case.
 */
public class FreeDrawOutputData {

    private final String layerId;
    private final String strokeId;
    private final String colour;
    private final double width;
    private final List<Point2D.Double> points;
    private final List<String> layerNames;

    public FreeDrawOutputData(String layerId, String strokeId, String colour, double width, List<Point2D.Double> points,
                              List<String> layerNames) {
        this.layerId = layerId;
        this.strokeId = strokeId;
        this.colour = colour;
        this.width = width;
        this.points = points;
        this.layerNames = layerNames;
    }

    public String getLayerId() {
        return layerId;
    }

    public String getStrokeId() {
        return strokeId;
    }

    public String getColour() {
        return colour;
    }

    public double getWidth() {
        return width;
    }

    public List<Point2D.Double> getPoints() {
        return points;
    }

    public List<String> getLayerNames() {
        return layerNames;
    }
}
