
package interface_adapter.manage_layers;

import entity.Layer;
import use_case.manage_layers.LayerInputData;
import use_case.manage_layers.ManageLayersInputBoundary;
import use_case.manage_layers.ReorderLayersInputData;

public class ManageLayersController {
    private final ManageLayersInputBoundary interactor;
    public ManageLayersController(ManageLayersInputBoundary interactor) { this.interactor = interactor; }

    public void reorderLayer(String projectId, Layer layer, int toIndex) {
        interactor.reorderLayer(new ReorderLayersInputData(projectId, layer, toIndex));
    }
    public void toggleVisibility(String projectId, Layer layer) {
        interactor.toggleVisibility(new LayerInputData(projectId, layer));
    }
    public void deleteLayer(String projectId, Layer layer) {
        interactor.deleteLayer(new LayerInputData(projectId, layer));
    }
}
