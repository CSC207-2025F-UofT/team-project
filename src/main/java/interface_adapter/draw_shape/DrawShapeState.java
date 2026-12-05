package interface_adapter.draw_shape;

import interface_adapter.canvas.CanvasState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The state for the Draw Shape View Model
 */
public class DrawShapeState {
    private String selectedShapeType = "CIRCLE"; // initial shape
    private String currentColour = "#000000"; // initial colour
    private String currentWidth = "3"; // initial width

    private List<String> layerNames = new ArrayList<>();

    private String error;

    public String getSelectedShapeType() {
        return selectedShapeType;
    }

    public void setSelectedShapeType(String selectedShapeType) {
        this.selectedShapeType = selectedShapeType;
    }

    public String getCurrentColour() {
        return currentColour;
    }

    public void setCurrentColour(String currentColour) {
        this.currentColour = currentColour;
    }

    public String getCurrentWidth() {
        return currentWidth;
    }

    public void setCurrentWidth(String currentWidth) {
        this.currentWidth = currentWidth;
    }

    public List<String> getLayerNames() {
        return Collections.unmodifiableList(layerNames);
    }

    public void setLayerNames(List<String> layerNames) {
        this.layerNames = new ArrayList<>(layerNames);
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
