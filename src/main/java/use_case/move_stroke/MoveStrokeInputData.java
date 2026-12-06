package use_case.move_stroke;

/**
 * The Input Data for the Move Stroke Use Case.
 */
public class MoveStrokeInputData {

    private final String layerId;
    private final String strokeId;
    private final double dx;
    private final double dy;

    public MoveStrokeInputData(String layerId, String strokeId, double dx, double dy) {
        this.layerId = layerId;
        this.strokeId = strokeId;
        this.dx = dx;
        this.dy = dy;
    }

    String getLayerId() {
        return layerId;
    }

    String getStrokeId() {
        return strokeId;
    }

    double getDx() {
        return dx;
    }

    double getDy() {
        return dy;
    }
}
