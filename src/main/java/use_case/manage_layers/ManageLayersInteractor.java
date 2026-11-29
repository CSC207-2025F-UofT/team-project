
package use_case.manage_layers;

import entity.Canvas;
import entity.Layer;

import java.util.List;

public class ManageLayersInteractor {

    /**
     * Returns the layers in their current stacking order.
     */
    public List<Layer> getLayers(Canvas canvas) {
        if (canvas == null) {
            throw new IllegalArgumentException("Canvas cannot be null.");
        }

        return canvas.getLayers();
    }

    /**
     * Moves a layer from one position to another.
     */
    public void reorderLayers(Canvas canvas, int fromIndex, int toIndex) {
        if (canvas == null) {
            throw new IllegalArgumentException("Canvas cannot be null.");
        }

        canvas.moveLayer(fromIndex, toIndex);
    }

    /**
     * Toggles the visibility of a selected layer.
     */
    public void toggleVisibility(Layer layer) {
        if (layer == null) {
            throw new IllegalArgumentException("Layer cannot be null.");
        }

        layer.toggleLayer();
    }
}
