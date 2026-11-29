
package interface_adapter.manage_layers;

import entity.Canvas;
import entity.Layer;
import use_case.manage_layers.ManageLayersInteractor;

import java.util.List;

public class ManageLayersController {

    private final ManageLayersInteractor interactor;

    public ManageLayersController(ManageLayersInteractor interactor) {
        this.interactor = interactor;
    }

    public List<Layer> getLayers(Canvas canvas) {
        return interactor.getLayers(canvas);
    }

    public void reorderLayers(Canvas canvas, int fromIndex, int toIndex) {
        interactor.reorderLayers(canvas, fromIndex, toIndex);
    }

    public void toggleVisibility(Layer layer) {
        interactor.toggleVisibility(layer);
    }
}
