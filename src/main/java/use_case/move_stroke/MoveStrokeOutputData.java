package use_case.move_stroke;

import java.awt.geom.Point2D;
import java.util.List;

/**
 * Output Data for the Move Stroke Use Case.
 */
public class MoveStrokeOutputData {

    private final String strokeId;
    private final List<Point2D.Double> points;

    public MoveStrokeOutputData(String strokeId, List<Point2D.Double> points) {
        this.strokeId = strokeId;
        this.points = points;
    }

    public String getStrokeId() {
        return strokeId;
    }

    public List<Point2D.Double> getPoints() {
        return points;
    }
}
