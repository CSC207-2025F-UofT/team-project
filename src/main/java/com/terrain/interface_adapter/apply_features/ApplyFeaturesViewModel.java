package com.terrain.interface_adapter.apply_features;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import com.terrain.use_case.apply_features.Feature;

// what the view model needs to know about the apply features use case
public class ApplyFeaturesViewModel {
    public static final String FEATURE_ADDED = "featureAdded";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private Feature addedFeature;

    public Feature getAddedFeature() {
        return addedFeature;
    }

    public void setAddedFeature(Feature addedFeature) {
        this.addedFeature = addedFeature;
    }

    public void firePropertyChanged(String propertyName) {
        support.firePropertyChange(propertyName, null, this);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
