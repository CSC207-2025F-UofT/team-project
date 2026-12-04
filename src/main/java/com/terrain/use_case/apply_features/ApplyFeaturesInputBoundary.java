package com.terrain.use_case.apply_features;


public interface ApplyFeaturesInputBoundary {

    void addFeature(FeatureType type);

    void removeFeature(Feature feature);

    void updateMapSize();
}
