package interface_adapter.undo_redo;

import entity.*;
import interface_adapter.canvas.*;
import interface_adapter.free_draw.*;
import interface_adapter.draw_shape.*;
import use_case.undo_redo.EditHistory;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Rebuilds display data from the edited project after every history change. */
public final class ProjectHistorySynchronizer implements Runnable {
    private final Supplier<Project> projectSource;
    private final EditHistory history;
    private final CanvasViewModel canvasModel;
    private final FreeDrawViewModel freeModel;
    private final DrawShapeViewModel shapeModel;

    public ProjectHistorySynchronizer(Supplier<Project> source, EditHistory history,
            CanvasViewModel canvas, FreeDrawViewModel free, DrawShapeViewModel shape) {
        this.projectSource = source;
        this.history = history;
        canvasModel = canvas; freeModel = free; shapeModel = shape;
    }
    @Override
    public void run() {
        Project project = projectSource.get();
        List<String> names = new ArrayList<>();
        List<CanvasState.DrawnImage> images = new ArrayList<>();
        FreeDrawState free = freeModel.getState();
        DrawShapeState shapes = shapeModel.getState();
        free.clearDrawnStrokes();
        shapes.clearDrawnShapes();
        boolean activeExists = false;
        if (project != null) {
            canvasModel.getState().setCanvas(project.getCanvas());
            for (Layer layer : project.getCanvas().getLayers()) {
                names.add(layer.getName());
                if (layer instanceof Drawing) {
                    if (layer.getLayerId().equals(free.getActiveLayerId())) activeExists = true;
                    if (layer.isVisible()) for (Stroke stroke : ((Drawing) layer).getStrokes()) {
                        free.addDrawnStroke(layer.getLayerId(), stroke.getStrokeId(),
                                stroke.getColour(), stroke.getWidth(), stroke.getPoints());
                    }
                } else if (layer instanceof Shape && layer.isVisible()) {
                    Shape s = (Shape) layer;
                    shapes.addDrawnShape(s.getLayerId(), s.getType().name(), s.getColour(),
                            s.getWidth(), s.getSize(), s.getX(), s.getY());
                } else if (layer instanceof Image) {
                    Image image = (Image) layer;
                    images.add(new CanvasState.DrawnImage(image.getEditedImage(),
                            image.getX(), image.getY(), image.isVisible()));
                }
            }
        }
        if (!activeExists) free.setActiveLayerId(null);
        CanvasState canvas = canvasModel.getState();
        if (!names.contains(canvas.getSelectedLayerName())) canvas.setSelectedLayerName(null);
        canvas.setImages(images); canvas.setLayerNames(names);
        canvas.setCanUndo(history.canUndo()); canvas.setCanRedo(history.canRedo());
        free.setLayerNames(names); shapes.setLayerNames(names);
        freeModel.notifyStateChanged(); shapeModel.notifyStateChanged();
        canvasModel.notifyStateChanged();
    }
}
