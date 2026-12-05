package interface_adapter.edit_image;

import interface_adapter.import_image.ImportImageState;
import interface_adapter.import_image.ImportImageViewModel;
import use_case.edit_image.EditImageOutputBoundary;
import use_case.edit_image.MoveImageOutputData;
import use_case.edit_image.ScaleImageOutputData;

public class EditImagePresenter implements EditImageOutputBoundary {

    private final ImportImageViewModel viewModel;

    public EditImagePresenter(ImportImageViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(MoveImageOutputData outputData) {
        final ImportImageState imageState = viewModel.getState();
        imageState.moveDrawnImage(outputData.getImageId(), outputData.getX(), outputData.getY());
        imageState.setErrorMessage(null);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareSuccessView(ScaleImageOutputData outputData) {
        final ImportImageState imageState = viewModel.getState();
        imageState.scaleDrawnImage(outputData.getImageId(), outputData.getImage());
        imageState.setErrorMessage(null);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final ImportImageState imageState = viewModel.getState();
        imageState.setErrorMessage(errorMessage);
        viewModel.notifyStateChanged();
    }
}
