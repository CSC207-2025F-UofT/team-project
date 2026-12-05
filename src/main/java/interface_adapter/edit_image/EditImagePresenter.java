package interface_adapter.edit_image;

import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import use_case.edit_image.EditImageOutputBoundary;
import use_case.edit_image.MoveImageOutputData;
import use_case.edit_image.ScaleImageOutputData;

public class EditImagePresenter implements EditImageOutputBoundary {

    private final CanvasViewModel viewModel;

    public EditImagePresenter(CanvasViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(MoveImageOutputData outputData) {
        final CanvasState canvasState = viewModel.getState();
        canvasState.moveDrawnImage(outputData.getImageId(), outputData.getX(), outputData.getY());
        canvasState.setErrorMessage(null);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareSuccessView(ScaleImageOutputData outputData) {
        final CanvasState canvasState = viewModel.getState();
        canvasState.scaleDrawnImage(outputData.getImageId(), outputData.getImage());
        canvasState.setErrorMessage(null);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final CanvasState canvasState = viewModel.getState();
        canvasState.setErrorMessage(errorMessage);
        viewModel.notifyStateChanged();
    }
}
