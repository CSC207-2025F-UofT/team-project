package interface_adapter.import_image;

import entity.Canvas;
import entity.Image;
import entity.Layer;
import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import use_case.import_image.ImportImageOutputBoundary;
import use_case.import_image.ImportImageOutputData;

import java.util.ArrayList;
import java.util.List;

public class ImportImagePresenter implements ImportImageOutputBoundary {

    private final ImportImageViewModel imageViewModel;

    public ImportImagePresenter(ImportImageViewModel imageViewModel) {
        this.imageViewModel = imageViewModel;
    }


    @Override
    public void prepareSuccessView(ImportImageOutputData outputData) {
        final ImportImageState imageState = imageViewModel.getState();
        imageState.addDrawnImage(outputData.getImageId(), outputData.getImage(), 0, 0, true);
        imageState.setErrorMessage(null);
        imageViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final ImportImageState imageState = imageViewModel.getState();
        imageState.setErrorMessage(errorMessage);
        imageViewModel.notifyStateChanged();

    }
}
