package use_case.free_draw;

import entity.Drawing;
import entity.Layer;
import entity.Project;
import entity.Stroke;
import use_case.undo_redo.AddStrokeCommand;
import use_case.undo_redo.CreateLayerCommand;
import use_case.undo_redo.EditHistory;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

/**
 * The Free Draw Interactor.
 */
public class FreeDrawInteractor implements FreeDrawInputBoundary {
    private final FreeDrawDataAccessInterface projectDataAccessObject;
    private final FreeDrawOutputBoundary freeDrawPresenter;
    private final EditHistory editHistory;

    public FreeDrawInteractor(FreeDrawDataAccessInterface freeDrawDataAccessInterface,
                              FreeDrawOutputBoundary freeDrawOutputBoundary,
                              EditHistory editHistory) {
        this.projectDataAccessObject = freeDrawDataAccessInterface;
        this.freeDrawPresenter = freeDrawOutputBoundary;
        this.editHistory = editHistory;
    }

    @Override
    public void execute(FreeDrawInputData freeDrawInputData) {
        final Project project = projectDataAccessObject.getCurrentProject();

        if (project == null) {
            freeDrawPresenter.prepareFailView("No project is open.");
        }
        else if (freeDrawInputData.getPoints().isEmpty()) {
            freeDrawPresenter.prepareFailView("A stroke needs at least one point.");
        }
        else {
            try {
                final Stroke stroke = new Stroke(freeDrawInputData.getColour(), freeDrawInputData.getWidth());
                for (Point2D.Double point : freeDrawInputData.getPoints()) {
                    stroke.addPoint(point.x, point.y);
                }

                Drawing drawing = findDrawing(project, freeDrawInputData.getLayerId());
                if (drawing == null) {
                    // No active drawing layer (Draw was just selected, or the layer was deleted):
                    // start a new drawing layer with this stroke
                    final String name = "Layer " + (project.getCanvas().getLayers().size() + 1);
                    drawing = new Drawing(name);
                    drawing.addStroke(stroke);

                    CreateLayerCommand drawingCommand = new CreateLayerCommand(project.getCanvas(), drawing);
                    editHistory.execute(drawingCommand);
                }
                else {
                    AddStrokeCommand strokeCommand = new AddStrokeCommand(drawing, stroke);
                    editHistory.execute(strokeCommand);
                }

                final List<String> layerNames = new ArrayList<>();
                for (Layer layer : project.getCanvas().getLayers()) {
                    layerNames.add(layer.getName());
                }

                final FreeDrawOutputData freeDrawOutputData = new FreeDrawOutputData(
                        drawing.getLayerId(), stroke.getStrokeId(), stroke.getColour(), stroke.getWidth(), stroke.getPoints(),
                        layerNames);
                freeDrawPresenter.prepareSuccessView(freeDrawOutputData);
            }
            catch (IllegalArgumentException ex) {
                // Stroke rejects invalid colours and non-positive widths
                freeDrawPresenter.prepareFailView(ex.getMessage());
            }
        }
    }

    /**
     * Finds the drawing layer with the given id on the project's canvas.
     * @return the drawing, or null if the id is null, the layer is gone, or it isn't a drawing
     */
    private Drawing findDrawing(Project project, String layerId) {
        if (layerId == null) {
            return null;
        }
        for (Layer layer : project.getCanvas().getLayers()) {
            if (layerId.equals(layer.getLayerId()) && layer instanceof Drawing) {
                return (Drawing) layer;
            }
        }
        return null;
    }
}
