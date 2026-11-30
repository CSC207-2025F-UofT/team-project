
package use_case.manage_layers;

import entity.Canvas;
import entity.Layer;
import Edithistory;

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
    public void reorderLayer(ReorderLayersInputData in) {
        Canvas canvas = dataAccess.getProject(in.getProjectId()).getCanvas();
        List<Layer> layers = canvas.getLayers();
        int from = layers.indexOf(in.getLayer());
        int to = in.getToIndex();

        if (from == -1) { presenter.prepareFailView("No layer selected."); return; }
        if (to < 0 || to >= layers.size()) { presenter.prepareFailView("Invalid layer position."); return; }

        if (from != to) {   // a no-op shouldn't go on the undo stack
            editHistory.executeCommand(new ReorderLayerCommand(canvas, from, to));
        }
        presenter.prepareSuccessView(new ManageLayersOutputData(canvas, in.getLayer()));
    }

    @Override
    public void toggleVisibility(LayerInputData in) {
        Canvas canvas = dataAccess.getProject(in.getProjectId()).getCanvas();
        if (in.getLayer() == null || !canvas.getLayers().contains(in.getLayer())) {
            presenter.prepareFailView("No layer selected."); return;
        }
        in.getLayer().toggleLayer();
        presenter.prepareSuccessView(new ManageLayersOutputData(canvas, in.getLayer()));
    }

    @Override
    public void deleteLayer(LayerInputData in) {
        Canvas canvas = dataAccess.getProject(in.getProjectId()).getCanvas();
        if (in.getLayer() == null || !canvas.getLayers().contains(in.getLayer())) {
            presenter.prepareFailView("No layer selected."); return;
        }
        editHistory.executeCommand(new DeleteLayerCommand(canvas, in.getLayer()));
        presenter.prepareSuccessView(new ManageLayersOutputData(canvas, null));
    }
}
