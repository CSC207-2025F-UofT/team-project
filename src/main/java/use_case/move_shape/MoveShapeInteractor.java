package use_case.move_shape;

import entity.Layer;
import entity.Project;
import entity.Shape;
import use_case.undo_redo.EditHistory;
import use_case.undo_redo.MoveLayerCommand;

/**
 * Moves a shape's layer to a new position on the canvas.
 */
public class MoveShapeInteractor implements MoveShapeInputBoundary {
    private final MoveShapeDataAccessInterface projectDataAccessObject;
    private final MoveShapeOutputBoundary moveShapePresenter;
    private final EditHistory editHistory;


    public MoveShapeInteractor(MoveShapeDataAccessInterface moveShapeDataAccessInterface,
                               MoveShapeOutputBoundary moveShapeOutputBoundary,
                               EditHistory editHistory) {
        this.projectDataAccessObject = moveShapeDataAccessInterface;
        this.moveShapePresenter = moveShapeOutputBoundary;
        this.editHistory = editHistory;
    }

    @Override
    public void execute(MoveShapeInputData moveShapeInputData) {
        final Project project = projectDataAccessObject.getCurrentProject();
        final Shape shape = findShape(project, moveShapeInputData.getLayerId());

        if (shape == null) {
            moveShapePresenter.prepareFailView("That shape no longer exists.");
        }
        else {
            MoveLayerCommand command = new MoveLayerCommand(shape, (int) moveShapeInputData.getNewX(),
                    (int) moveShapeInputData.getNewY());
            editHistory.execute(command);

            final MoveShapeOutputData moveShapeOutputData =
                    new MoveShapeOutputData(shape.getLayerId(), shape.getX(), shape.getY());
            moveShapePresenter.prepareSuccessView(moveShapeOutputData);
        }
    }

    /**
     * Finds the shape layer with given id on the project's canvas.
     * @return the shape, or null if there is no such layer or it isn't a shape
     */
    private Shape findShape(Project project, String layerId) {
        if (project == null || layerId == null) {
            return null;
        }
        for (Layer layer : project.getCanvas().getLayers()) {
            if (layerId.equals(layer.getLayerId()) && layer instanceof Shape) {
                return (Shape) layer;
            }
        }
        return null;
    }
}
