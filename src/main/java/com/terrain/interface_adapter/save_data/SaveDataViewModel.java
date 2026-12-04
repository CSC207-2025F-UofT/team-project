package com.terrain.interface_adapter.save_data;

import com.terrain.entity.model.WorldSetting;
import com.terrain.use_case.apply_features.Feature;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

// view model for save data use case
public class SaveDataViewModel {
    public static final String MESSAGE = "message";
    public static final String LOADED = "loaded";
    private WorldSetting world;
    private List<Feature> features = List.of();
    private long seed;

    public void setLoaded(WorldSetting world, List<Feature> features, long seed) {
        this.world = world;
        this.features = features;
        this.seed = seed;
    }
    public WorldSetting getWorld() { return world; }
    public List<Feature> getFeatures() { return features; }

    // hook to notify listeners when the message changes, so the view can display it
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private String message = "";

    public String getMessage() {
        return message;
    }

    public long getSeed() {
        return seed;
    }

    public void displayMessage(String message) {
        this.message = message;
        // notify listeners that the message has changed
        support.firePropertyChange(MESSAGE, null, this);
    }

    public void firePropertyChanged(String propertyName) {
        support.firePropertyChange(propertyName, null, this);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
