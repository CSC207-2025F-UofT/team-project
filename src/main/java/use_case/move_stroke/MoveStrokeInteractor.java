package use_case.move_stroke;

import use_case.undo_redo.*;

import entity.Drawing;
import entity.Layer;
import entity.Project;
import entity.Stroke;

/**
 * The Move Stroke Interactor. Moves one stroke on a drawing layer by a given amount.
 */
public class MoveStrokeInteractor implements MoveStrokeInputBoundary {
    private final MoveStrokeDataAccessInterface projectDataAccessObject;
    private final EditHistory editHistory;
    private final MoveStrokeOutputBoundary moveStrokePresenter;

    public MoveStrokeInteractor(MoveStrokeDataAccessInterface dao, MoveStrokeOutputBoundary presenter) {
        this(dao, presenter, new EditHistory());
    }

    public MoveStrokeInteractor(MoveStrokeDataAccessInterface moveStrokeDataAccessInterface,
                                MoveStrokeOutputBoundary moveStrokeOutputBoundary, EditHistory editHistory) {
        this.editHistory = java.util.Objects.requireNonNull(editHistory);
        this.projectDataAccessObject = moveStrokeDataAccessInterface;
        this.moveStrokePresenter = moveStrokeOutputBoundary;
    }

    @Override
    public void execute(MoveStrokeInputData moveStrokeInputData) {
        final Project project = projectDataAccessObject.getCurrentProject();
        final Stroke stroke = findStroke(project, moveStrokeInputData.getLayerId(),
                moveStrokeInputData.getStrokeId());

        if (stroke == null) {
            moveStrokePresenter.prepareFailView("That stroke no longer exists.");
        }
        else {
            editHistory.execute(new MoveStrokeCommand(stroke,
                    moveStrokeInputData.getDx(), moveStrokeInputData.getDy()));
            projectDataAccessObject.save(project);

            final MoveStrokeOutputData moveStrokeOutputData =
                    new MoveStrokeOutputData(stroke.getStrokeId(), stroke.getPoints());
            moveStrokePresenter.prepareSuccessView(moveStrokeOutputData);
        }
    }

    /**
     * Finds a stroke on the drawing layer with the given id.
     * @return the stroke, or null if the layer or stroke doesn't exist
     */
    private Stroke findStroke(Project project, String layerId, String strokeId) {
        if (project == null || layerId == null || strokeId == null) {
            return null;
        }
        for (Layer layer : project.getCanvas().getLayers()) {
            if (layerId.equals(layer.getLayerId()) && layer instanceof Drawing) {
                for (Stroke stroke : ((Drawing) layer).getStrokes()) {
                    if (strokeId.equals(stroke.getStrokeId())) {
                        return stroke;
                    }
                }
            }
        }
        return null;
    }
}
