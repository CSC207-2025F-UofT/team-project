package interface_adapter.free_draw;

import interface_adapter.canvas.CanvasState;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The state for the Free Draw View Model.
 */
public class FreeDrawState {
    // What the user has currently chosen in the toolbar
    private String activeLayerId;
    private String currentColour = "#000000";
    private double currentWidth = 3.0;

    // The names of the layers on the canvas, for the Layers list
    private List<String> layerNames = new ArrayList<>();

    private boolean hasUnsavedChanges;
    private String error;

    public String getActiveLayerId() {
        return activeLayerId;
    }

    public void setActiveLayerId(String activeLayerId) {
        this.activeLayerId = activeLayerId;
    }

    public String getCurrentColour() {
        return currentColour;
    }

    public void setCurrentColour(String currentColour) {
        this.currentColour = currentColour;
    }

    public double getCurrentWidth() {
        return currentWidth;
    }

    public void setCurrentWidth(double currentWidth) {
        this.currentWidth = currentWidth;
    }

    public List<String> getLayerNames() {
        return Collections.unmodifiableList(layerNames);
    }

    public void setLayerNames(List<String> layerNames) {
        this.layerNames = new ArrayList<>(layerNames);
    }

    public boolean hasUnsavedChanges() {
        return hasUnsavedChanges;
    }

    public void setHasUnsavedChanges(boolean hasUnsavedChanges) {
        this.hasUnsavedChanges = hasUnsavedChanges;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
