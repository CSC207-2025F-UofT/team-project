package interface_adapter.move_shape;

import interface_adapter.draw_shape.DrawShapeState;
import interface_adapter.draw_shape.DrawShapeViewModel;
import use_case.move_shape.MoveShapeOutputBoundary;
import use_case.move_shape.MoveShapeOutputData;

/**
 * The Presenter for the Move Shape Use Case and updates the same view model as Draw Shape.
 */
public class MoveShapePresenter implements MoveShapeOutputBoundary {

    private final DrawShapeViewModel drawShapeViewModel;

    public MoveShapePresenter(DrawShapeViewModel drawShapeViewModel) {
        this.drawShapeViewModel = drawShapeViewModel;
    }

    @Override
    public void prepareSuccessView(MoveShapeOutputData outputData) {
        final DrawShapeState drawShapeState = drawShapeViewModel.getState();
        drawShapeState.moveDrawnShape(outputData.getLayerId(), outputData.getX(), outputData.getY());
        drawShapeState.setError(null);
        drawShapeViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final DrawShapeState drawShapeState = drawShapeViewModel.getState();
        drawShapeState.setError(error);
        drawShapeViewModel.notifyStateChanged();
    }
}
