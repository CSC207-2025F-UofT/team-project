package interface_adapter.manage_layers;

import entity.Canvas;
import entity.Image;
import entity.Layer;
import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import use_case.manage_layers.ManageLayersOutputBoundary;
import use_case.manage_layers.ManageLayersOutputData;

import java.util.ArrayList;
import java.util.List;

public class ManageLayersPresenter implements ManageLayersOutputBoundary {

    private final CanvasViewModel canvasViewModel;

    public ManageLayersPresenter(CanvasViewModel canvasViewModel) {
        this.canvasViewModel = canvasViewModel;
    }

    @Override
    public void prepareSuccessView(ManageLayersOutputData outputData) {
        final CanvasState canvasState = canvasViewModel.getState();
        final Canvas canvas = outputData.getUpdatedCanvas();

        final List<String> layerNames = new ArrayList<>();
        final List<CanvasState.DrawnImage> drawnImages = new ArrayList<>();
        for (Layer layer : canvas.getLayers()) {
            layerNames.add(layer.getName());
            if (layer instanceof Image) {
                final Image image = (Image) layer;
                drawnImages.add(new CanvasState.DrawnImage(
                        image.getEditedImage(), image.getX(), image.getY(), image.isVisible()));
            }
        }

        canvasState.setLayerNames(layerNames);
        canvasState.setImages(drawnImages);
        canvasState.setSelectedLayerName(outputData.getSelectedLayerName());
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