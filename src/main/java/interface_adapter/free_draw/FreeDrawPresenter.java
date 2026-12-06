package interface_adapter.free_draw;

import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import use_case.free_draw.FreeDrawOutputBoundary;
import use_case.free_draw.FreeDrawOutputData;

/**
 * The Presenter for the Free Draw Use Case.
 */
public class FreeDrawPresenter implements FreeDrawOutputBoundary {

    private final FreeDrawViewModel freeDrawViewModel;
    private final CanvasViewModel canvasViewModel;

    public FreeDrawPresenter(FreeDrawViewModel freeDrawViewModel, CanvasViewModel canvasViewModel) {
        this.freeDrawViewModel = freeDrawViewModel;
        this.canvasViewModel = canvasViewModel;
    }

    @Override
    public void prepareSuccessView(FreeDrawOutputData outputData) {
        final FreeDrawState freeDrawState = freeDrawViewModel.getState();
        final CanvasState canvasState = canvasViewModel.getState();
        canvasState.addDrawnStroke(outputData.getLayerId(), outputData.getStrokeId(), outputData.getColour(), outputData.getWidth(), outputData.getPoints());
        // Keep drawing on this layer until the Draw tool is selected again
        freeDrawState.setActiveLayerId(outputData.getLayerId());
        freeDrawState.setLayerNames(outputData.getLayerNames());
        canvasState.setLayerNames(outputData.getLayerNames());
        freeDrawState.setHasUnsavedChanges(true);
        freeDrawState.setError(null);
        freeDrawViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final FreeDrawState freeDrawState = freeDrawViewModel.getState();
        freeDrawState.setError(error);
        freeDrawViewModel.notifyStateChanged();
    }
}
