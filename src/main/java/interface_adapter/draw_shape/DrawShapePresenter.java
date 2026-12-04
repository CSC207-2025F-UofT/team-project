package interface_adapter.draw_shape;

import use_case.draw_shape.DrawShapeOutputBoundary;
import use_case.draw_shape.DrawShapeOutputData;

/**
 * The Presenter for the Draw Shape Use Case.
 */
public class DrawShapePresenter implements DrawShapeOutputBoundary {

    private final DrawShapeViewModel drawShapeViewModel;

    public DrawShapePresenter(DrawShapeViewModel drawShapeViewModel) {
        this.drawShapeViewModel = drawShapeViewModel;
    }

    @Override
    public void prepareSuccessView(DrawShapeOutputData outputData) {
        final DrawShapeState drawShapeState = drawShapeViewModel.getState();
        drawShapeState.addDrawnShape(outputData.getLayerId(), outputData.getShapeType(), outputData.getColour(),
                outputData.getWidth(), outputData.getSize(), outputData.getX(), outputData.getY());
        drawShapeState.setLayerNames(outputData.getLayerNames());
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
