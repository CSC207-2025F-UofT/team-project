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

    private final CanvasViewModel canvasViewModel;

    public ImportImagePresenter(CanvasViewModel canvasViewModel) {
        this.canvasViewModel = canvasViewModel;
    }


    @Override
    public void prepareSuccessView(ImportImageOutputData outputData) {
        final CanvasState canvasState = canvasViewModel.getState();
        final Canvas canvas = outputData.getUpdatedCanvas();

        final List<String> layerNames = new ArrayList<>();
        final List<CanvasState.DrawnImage> images = new ArrayList<>();
        for (Layer layer : canvas.getLayers()) {
            layerNames.add(layer.getName());
            if (layer instanceof Image) {
                final Image image = (Image) layer;
                images.add(new CanvasState.DrawnImage(
                        image.getEditedImage(), image.getX(), image.getY(), image.isVisible()));
            }
        }
        canvasState.setLayerNames(layerNames);
        canvasState.setImages(images);
        canvasState.setErrorMessage("");
        canvasViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final CanvasState canvasState = canvasViewModel.getState();
        canvasState.setErrorMessage(errorMessage);
        canvasViewModel.notifyStateChanged();

    }
}
