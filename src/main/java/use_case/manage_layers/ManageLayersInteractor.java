package use_case.manage_layers;

import entity.Canvas;
import entity.Layer;
import use_case.undo_redo.DeleteLayerCommand;
import use_case.undo_redo.EditHistory;
import use_case.undo_redo.ReorderLayerCommand;

import java.util.List;

public class ManageLayersInteractor implements ManageLayersInputBoundary {
    private final ManageLayersDataAccessInterface dataAccess;
    private final EditHistory editHistory;
    private final ManageLayersOutputBoundary presenter;

    public ManageLayersInteractor(ManageLayersDataAccessInterface dataAccess,
                                  EditHistory editHistory,
                                  ManageLayersOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.editHistory = editHistory;
        this.presenter = presenter;
    }

    @Override
    public void reorderLayer(ReorderLayersInputData inputData) {
        final Canvas canvas = dataAccess.getProject(inputData.getProjectId()).getCanvas();
        final List<Layer> layers = canvas.getLayers();
        final Layer layer = inputData.getLayer();
        final int toIndex = inputData.getToIndex();

        if (layer == null || !layers.contains(layer)) {
            presenter.prepareFailView("No layer selected.");
        }
        else if (toIndex < 0 || toIndex >= layers.size()) {
            presenter.prepareFailView("Invalid layer position.");
        }
        else {
            // skip the undo stack if the layer isn't actually moving
            if (layers.indexOf(layer) != toIndex) {
                editHistory.execute(new ReorderLayerCommand(canvas, layer, toIndex));
            }
            presenter.prepareSuccessView(new ManageLayersOutputData(canvas));
        }
    }

    @Override
    public void toggleVisibility(LayerInputData inputData) {
        final Canvas canvas = dataAccess.getProject(inputData.getProjectId()).getCanvas();
        final Layer layer = inputData.getLayer();

        if (layer == null || !canvas.getLayers().contains(layer)) {
            presenter.prepareFailView("No layer selected.");
        }
        else {
            layer.toggleLayer();
            presenter.prepareSuccessView(new ManageLayersOutputData(canvas));
        }
    }

    @Override
    public void deleteLayer(LayerInputData inputData) {
        final Canvas canvas = dataAccess.getProject(inputData.getProjectId()).getCanvas();
        final Layer layer = inputData.getLayer();

        if (layer == null || !canvas.getLayers().contains(layer)) {
            presenter.prepareFailView("No layer selected.");
        }
        else {
            editHistory.execute(new DeleteLayerCommand(canvas, layer));
            presenter.prepareSuccessView(new ManageLayersOutputData(canvas));
        }
    }
}