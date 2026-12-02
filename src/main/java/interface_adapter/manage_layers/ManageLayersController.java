package interface_adapter.manage_layers;

import use_case.manage_layers.LayerInputData;
import use_case.manage_layers.ManageLayersInputBoundary;
import use_case.manage_layers.ReorderLayersInputData;

public class ManageLayersController {
    private final ManageLayersInputBoundary interactor;

    public ManageLayersController(ManageLayersInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void reorderLayer(String projectId, int fromIndex, int toIndex) {
        interactor.reorderLayer(new ReorderLayersInputData(projectId, fromIndex, toIndex));
    }

    public void toggleVisibility(String projectId, int layerIndex) {
        interactor.toggleVisibility(new LayerInputData(projectId, layerIndex));
    }

    public void deleteLayer(String projectId, int layerIndex) {
        interactor.deleteLayer(new LayerInputData(projectId, layerIndex));
    }
}