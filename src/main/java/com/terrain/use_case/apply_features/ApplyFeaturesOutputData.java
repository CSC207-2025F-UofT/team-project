package com.terrain.use_case.apply_features;

// intellej wants to convert to record but ion wanna
public class ApplyFeaturesOutputData {
    private final Feature feature;

    public ApplyFeaturesOutputData(Feature feature) {
        this.feature = feature;
    }

    public Feature getFeature() {
        return feature;
    }
}
