package interface_adapter.move_shape;

import use_case.move_shape.MoveShapeInputBoundary;
import use_case.move_shape.MoveShapeInputData;

public class MoveShapeController {
    private final MoveShapeInputBoundary moveShapeUseCaseInteractor;

    public MoveShapeController(MoveShapeInputBoundary moveShapeUseCaseInteractor) {
        this.moveShapeUseCaseInteractor = moveShapeUseCaseInteractor;
    }

    /**
     * Moves a shape to a new position on the canvas.
     * @param layerId the id of the shape's layer
     * @param newX the new x position of the shape's top-left corner
     * @param newY the new y position of the shape's top-left corner
     */
    public void execute(String layerId, double newX, double newY) {
        final MoveShapeInputData moveShapeInputData = new MoveShapeInputData(layerId, newX, newY);
        moveShapeUseCaseInteractor.execute(moveShapeInputData);
    }
}
