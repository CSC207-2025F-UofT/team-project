package use_case.move_shape;

/**
 * Output Data for the Move Shape Use Case.
 */
public class MoveShapeOutputData {

    private final String layerId;
    private final double x;
    private final double y;

    public MoveShapeOutputData(String layerId, double x, double y) {
        this.layerId = layerId;
        this.x = x;
        this.y = y;
    }

    public String getLayerId() {
        return layerId;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}
