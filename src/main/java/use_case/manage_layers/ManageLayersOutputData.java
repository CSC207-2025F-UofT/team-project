package use_case.manage_layers;

import entity.Canvas;
import entity.Layer;

public class ManageLayersOutputData {
    private final Canvas canvas;
    private final Layer selectedLayer;   // null after a delete
    public ManageLayersOutputData(Canvas canvas, Layer selectedLayer) {
        this.canvas = canvas; this.selectedLayer = selectedLayer;
    }
    public Canvas getCanvas() { return canvas; }
    public Layer getSelectedLayer() { return selectedLayer; }
}
