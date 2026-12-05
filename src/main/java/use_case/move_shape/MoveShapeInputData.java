package use_case.move_shape;

/**
 * The Input Data for the Move Shape Use Case.
 */
public class MoveShapeInputData {

    private final String layerId;
    private final double newX;
    private final double newY;

    /**
     * @param layerId the id of the shape's layer
     * @param newX the new x position of the shape's top-left corner
     * @param newY the new y position of the shape's top-left corner
     */
    public MoveShapeInputData(String layerId, double newX, double newY) {
        this.layerId = layerId;
        this.newX = newX;
        this.newY = newY;
    }

    String getLayerId() {
        return layerId;
    }

    double getNewX() {
        return newX;
    }

    double getNewY() {
        return newY;
    }
}
