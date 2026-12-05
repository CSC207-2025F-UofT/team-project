package interface_adapter.move_stroke;

import interface_adapter.free_draw.FreeDrawState;
import interface_adapter.free_draw.FreeDrawViewModel;
import use_case.move_stroke.MoveStrokeOutputBoundary;
import use_case.move_stroke.MoveStrokeOutputData;

/**
 * The Presenter for the Move Stroke Use Case.
 */
public class MoveStrokePresenter implements MoveStrokeOutputBoundary {

    private final FreeDrawViewModel freeDrawViewModel;

    public MoveStrokePresenter(FreeDrawViewModel freeDrawViewModel) {
        this.freeDrawViewModel = freeDrawViewModel;
    }

    @Override
    public void prepareSuccessView(MoveStrokeOutputData outputData) {
        final FreeDrawState freeDrawState = freeDrawViewModel.getState();
        freeDrawState.moveDrawnStroke(outputData.getStrokeId(), outputData.getPoints());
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
