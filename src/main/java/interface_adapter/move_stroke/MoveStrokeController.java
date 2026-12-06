package interface_adapter.move_stroke;

import use_case.move_stroke.MoveStrokeInputBoundary;
import use_case.move_stroke.MoveStrokeInputData;

public class MoveStrokeController {
    private final MoveStrokeInputBoundary moveStrokeUseCaseInteractor;

    public MoveStrokeController(MoveStrokeInputBoundary moveStrokeUseCaseInteractor) {
        this.moveStrokeUseCaseInteractor = moveStrokeUseCaseInteractor;
    }

    /**
     * Executes the Move Stroke Use Case. Called by the View when the user finishes dragging a stroke.
     * @param layerId the id of the drawing layer the stroke is on
     * @param strokeId the id of the stroke
     * @param dx how far the stroke was dragged right
     * @param dy how far the stroke was dragged down
     */
    public void execute(String layerId, String strokeId, double dx, double dy) {
        final MoveStrokeInputData moveStrokeInputData = new MoveStrokeInputData(layerId, strokeId, dx, dy);

        moveStrokeUseCaseInteractor.execute(moveStrokeInputData);
    }
}
