package use_case.manage_layers;

import entity.Canvas;
import entity.Layer;
import use_case.undo_redo.DeleteLayerCommand;
import use_case.undo_redo.EditHistory;
import use_case.undo_redo.ReorderLayerCommand;
import use_case.undo_redo.ToggleVisibilityCommand;

import java.util.List;

public class ManageLayersInteractor implements ManageLayersInputBoundary {
    private final ManageLayersDataAccessInterface projectDataAccess;
    private final EditHistory editHistory;
    private final ManageLayersOutputBoundary presenter;

    public ManageLayersInteractor(ManageLayersDataAccessInterface projectDataAccess,
                                  EditHistory editHistory,
                                  ManageLayersOutputBoundary presenter) {
        this.projectDataAccess = projectDataAccess;
        this.editHistory = editHistory;
        this.presenter = presenter;
    }

    @Override
    public void reorderLayer(ReorderLayersInputData inputData) {
        final Canvas canvas = projectDataAccess.getProject(inputData.getProjectId()).getCanvas();
        final List<Layer> layers = canvas.getLayers();
        final int from = inputData.getFromIndex();
        final int to = inputData.getToIndex();

        if (!isValidIndex(layers, from)) {
            presenter.prepareFailView("No layer selected.");
        }
        else if (!isValidIndex(layers, to)) {
            presenter.prepareFailView("Invalid layer position.");
        }
        else {
            final Layer layer = layers.get(from);
            if (from != to) {
                editHistory.execute(new ReorderLayerCommand(canvas, layer, to));
            }
            presenter.prepareSuccessView(new ManageLayersOutputData(canvas, layer.getName()));
        }
    }

    @Override
    public void toggleVisibility(LayerInputData inputData) {
        final Canvas canvas = projectDataAccess.getProject(inputData.getProjectId()).getCanvas();
        final List<Layer> layers = canvas.getLayers();
        final int index = inputData.getLayerIndex();

        if (!isValidIndex(layers, index)) {
            presenter.prepareFailView("No layer selected.");
        }
        else {
            final Layer layer = layers.get(index);
            editHistory.execute(new ToggleVisibilityCommand(layer));
            presenter.prepareSuccessView(new ManageLayersOutputData(canvas, layer.getName()));
        }
    }

    @Override
    public void deleteLayer(LayerInputData inputData) {
        final Canvas canvas = projectDataAccess.getProject(inputData.getProjectId()).getCanvas();
        final List<Layer> layers = canvas.getLayers();
        final int index = inputData.getLayerIndex();

        if (!isValidIndex(layers, index)) {
            presenter.prepareFailView("No layer selected.");
        }
        else {
            editHistory.execute(new DeleteLayerCommand(canvas, layers.get(index)));
            presenter.prepareSuccessView(new ManageLayersOutputData(canvas, null));
        }
    }

    private boolean isValidIndex(List<Layer> layers, int index) {
        return index >= 0 && index < layers.size();
    }
}