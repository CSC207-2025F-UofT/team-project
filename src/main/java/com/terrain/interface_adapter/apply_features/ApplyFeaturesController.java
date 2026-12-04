package com.terrain.interface_adapter.apply_features;

import com.terrain.use_case.apply_features.ApplyFeaturesInputBoundary;
import com.terrain.use_case.apply_features.Feature;
import com.terrain.use_case.apply_features.FeatureType;

public class ApplyFeaturesController {
    private final ApplyFeaturesInputBoundary applyFeaturesInteractor;

    public ApplyFeaturesController(ApplyFeaturesInputBoundary applyFeaturesInteractor) {
        this.applyFeaturesInteractor = applyFeaturesInteractor;
    }

    // "Add feature" button.
    public void onNewFeature(FeatureType type) {
        applyFeaturesInteractor.addFeature(type);
    }

    public void onRemoveFeature(Feature feature) {
        applyFeaturesInteractor.removeFeature(feature);
    }

    // Call after the world dimensions change.
    public void onWorldSizeChanged() {
        applyFeaturesInteractor.updateMapSize();
    }
}
