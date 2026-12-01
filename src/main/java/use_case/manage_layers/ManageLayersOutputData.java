package use_case.manage_layers;

import entity.Canvas;

public class ManageLayersOutputData {
    private final Canvas updatedCanvas;

    public ManageLayersOutputData(Canvas updatedCanvas) {
        this.updatedCanvas = updatedCanvas;
    }

    public Canvas getUpdatedCanvas() {
        return updatedCanvas;
    }
}
