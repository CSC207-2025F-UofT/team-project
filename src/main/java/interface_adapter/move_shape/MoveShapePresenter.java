package interface_adapter.move_shape;

import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import interface_adapter.draw_shape.DrawShapeState;
import interface_adapter.draw_shape.DrawShapeViewModel;
import use_case.move_shape.MoveShapeOutputBoundary;
import use_case.move_shape.MoveShapeOutputData;

/**
 * Updates the same view model as Draw Shape.
 */
public class MoveShapePresenter implements MoveShapeOutputBoundary {

    private final DrawShapeViewModel drawShapeViewModel;
    private final CanvasViewModel canvasViewModel;

    public MoveShapePresenter(DrawShapeViewModel drawShapeViewModel, CanvasViewModel canvasViewModel) {
        this.drawShapeViewModel = drawShapeViewModel;
        this.canvasViewModel = canvasViewModel;
    }

    @Override
    public void prepareSuccessView(MoveShapeOutputData outputData) {
        final DrawShapeState drawShapeState = drawShapeViewModel.getState();
        final CanvasState canvasState = canvasViewModel.getState();
        canvasState.moveDrawnShape(outputData.getLayerId(), outputData.getX(), outputData.getY());
        drawShapeState.setError(null);
        drawShapeViewModel.notifyStateChanged();
        canvasViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final DrawShapeState drawShapeState = drawShapeViewModel.getState();
        drawShapeState.setError(error);
        drawShapeViewModel.notifyStateChanged();
    }
}
