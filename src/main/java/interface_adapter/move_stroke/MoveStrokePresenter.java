package interface_adapter.move_stroke;

import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import interface_adapter.free_draw.FreeDrawState;
import interface_adapter.free_draw.FreeDrawViewModel;
import use_case.move_stroke.MoveStrokeOutputBoundary;
import use_case.move_stroke.MoveStrokeOutputData;

/**
 * The Presenter for the Move Stroke Use Case.
 */
public class MoveStrokePresenter implements MoveStrokeOutputBoundary {

    private final FreeDrawViewModel freeDrawViewModel;
    private final CanvasViewModel canvasViewModel;

    public MoveStrokePresenter(FreeDrawViewModel freeDrawViewModel, CanvasViewModel canvasViewModel) {
        this.freeDrawViewModel = freeDrawViewModel;
        this.canvasViewModel = canvasViewModel;
    }

    @Override
    public void prepareSuccessView(MoveStrokeOutputData outputData) {
        final FreeDrawState freeDrawState = freeDrawViewModel.getState();
        final CanvasState canvasState = canvasViewModel.getState();
        canvasState.moveDrawnStroke(outputData.getStrokeId(), outputData.getPoints());
        freeDrawState.setHasUnsavedChanges(true);
        freeDrawState.setError(null);
        freeDrawViewModel.notifyStateChanged();
        canvasViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final FreeDrawState freeDrawState = freeDrawViewModel.getState();
        freeDrawState.setError(error);
        freeDrawViewModel.notifyStateChanged();
    }
}
