package interface_adapter.import_image;

import entity.*;
import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import interface_adapter.canvas.DrawnLayer;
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
        final List<DrawnLayer> drawnLayers = new ArrayList<>();
        for (Layer layer : canvas.getLayers()) {
            layerNames.add(layer.getName());
            if (layer instanceof Image) {
                final Image image = (Image) layer;
                drawnLayers.add(new CanvasState.DrawnImage(
                        image.getEditedImage(), image.getX(), image.getY(), image.isVisible(), image.getLayerId()));
            } else if (layer instanceof Shape) {
                final Shape shape = (Shape) layer;
                drawnLayers.add(new CanvasState.DrawnShape(
                        shape.getLayerId(), shape.getType().toString(), shape.getColour(), shape.getWidth(), shape.getSize(),
                        shape.getX(), shape.getY(), shape.isVisible()
                ));
            } else if (layer instanceof Drawing) {
                final Drawing drawing = (Drawing) layer;
                final List<CanvasState.DrawnStroke> strokes = new ArrayList<>();
                for (Stroke stroke: drawing.getStrokes()) {
                    strokes.add(new CanvasState.DrawnStroke(
                            drawing.getLayerId(), stroke.getStrokeId(), stroke.getColour(), stroke.getWidth(), stroke.getPoints()
                    ));
                }
                drawnLayers.add(new CanvasState.DrawnDrawing(
                        drawing.getLayerId(), drawing.isVisible(), strokes
                ));
            }
        }
        canvasState.setLayerNames(layerNames);
        canvasState.setLayers(drawnLayers);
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
