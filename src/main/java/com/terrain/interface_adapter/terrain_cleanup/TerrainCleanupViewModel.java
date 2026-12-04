package com.terrain.interface_adapter.terrain_cleanup;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import com.terrain.interface_adapter.ColorPalette;

/**
 * What the view needs to show the result of a terrain cleanup.
 * Fires "cleaned" on success and "error" on failure.
 */
public class TerrainCleanupViewModel {
    public static final String CLEANED = "cleaned";
    public static final String ERROR = "error";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private ColorPalette.Rgb[][] colors; // indexed [x][y]
    private String summary = "";
    private String error = "";

    public ColorPalette.Rgb[][] getColors() {
        return colors;
    }

    public void setColors(ColorPalette.Rgb[][] colors) {
        this.colors = colors;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public void firePropertyChanged(String propertyName) {
        support.firePropertyChange(propertyName, null, this);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
