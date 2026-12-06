package interface_adapter.draw_shape;

import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import use_case.draw_shape.DrawShapeOutputBoundary;
import use_case.draw_shape.DrawShapeOutputData;

/**
 * The Presenter for the Draw Shape Use Case.
 */
public class DrawShapePresenter implements DrawShapeOutputBoundary {

    private final DrawShapeViewModel drawShapeViewModel;
    private final CanvasViewModel canvasViewModel;

    public DrawShapePresenter(DrawShapeViewModel drawShapeViewModel, CanvasViewModel canvasViewModel) {
        this.drawShapeViewModel = drawShapeViewModel;
        this.canvasViewModel = canvasViewModel;
    }

    @Override
    public void prepareSuccessView(DrawShapeOutputData outputData) {
        final DrawShapeState drawShapeState = drawShapeViewModel.getState();
        final CanvasState canvasState = canvasViewModel.getState();
        canvasState.addDrawnShape(outputData.getLayerId(), outputData.getShapeType(), outputData.getColour(),
                outputData.getWidth(), outputData.getSize(), outputData.getX(), outputData.getY(), outputData.isVisible());
        drawShapeState.setLayerNames(outputData.getLayerNames());
        canvasState.setLayerNames(outputData.getLayerNames());
        drawShapeState.setError(null);
        drawShapeViewModel.notifyStateChanged();
        canvasViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final DrawShapeState drawShapeState = drawShapeViewModel.getState();
        drawShapeState.setError(error);
        drawShapeViewModel.notifyStateChanged();
        canvasViewModel.notifyStateChanged();
    }
}
