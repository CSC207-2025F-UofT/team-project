package use_case.manage_layers;

import entity.Canvas;

public class ManageLayersOutputData {
    private final Canvas updatedCanvas;
    private final String selectedLayerName;   // null after a delete

    public ManageLayersOutputData(Canvas updatedCanvas, String selectedLayerName) {
        this.updatedCanvas = updatedCanvas;
        this.selectedLayerName = selectedLayerName;
    }

    public Canvas getUpdatedCanvas() { return updatedCanvas; }
    public String getSelectedLayerName() { return selectedLayerName; }
}
