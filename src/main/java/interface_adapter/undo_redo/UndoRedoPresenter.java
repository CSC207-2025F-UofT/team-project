package interface_adapter.undo_redo;

import java.util.Objects;

import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import use_case.undo_redo.UndoRedoOutputBoundary;
import use_case.undo_redo.UndoRedoOutputData;

/**
 * Presents undo/redo results through the shared canvas view model.
 */
public class UndoRedoPresenter implements UndoRedoOutputBoundary {
    private final CanvasViewModel canvasViewModel;

    public UndoRedoPresenter(CanvasViewModel canvasViewModel) {
        this.canvasViewModel = Objects.requireNonNull(
                canvasViewModel, "Canvas view model cannot be null.");
    }

    @Override
    public void prepareSuccessView(UndoRedoOutputData outputData) {
        updateState(outputData, "");
    }

    @Override
    public void prepareFailView(String message,
                                UndoRedoOutputData outputData) {
        updateState(outputData, message);
    }

    private void updateState(UndoRedoOutputData outputData,
                             String message) {
        CanvasState currentState = canvasViewModel.getState();

        currentState.setCanUndo(outputData.canUndo());
        currentState.setCanRedo(outputData.canRedo());
        currentState.setErrorMessage(message);

        canvasViewModel.notifyStateChanged();
    }
}