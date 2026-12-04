package com.terrain.interface_adapter.generate_terrain;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import com.terrain.interface_adapter.ColorPalette;

// view model for generate terrain use case
public class GenerateTerrainViewModel {
    public static final String GENERATED = "generated";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private ColorPalette.Rgb[][] colors; // indexed [x][y]

    public ColorPalette.Rgb[][] getColors() {
        return colors;
    }

    // called by presenter to set the colors after generation
    public void setColors(ColorPalette.Rgb[][] colors) {
        this.colors = colors;
    }

    public void firePropertyChanged(String propertyName) {
        support.firePropertyChange(propertyName, null, this);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
