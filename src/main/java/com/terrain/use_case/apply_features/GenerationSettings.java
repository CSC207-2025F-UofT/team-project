package com.terrain.use_case.apply_features;

import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

import com.terrain.entity.model.WorldSetting;

// Everything the user controls: seed, world settings, and the ordered list of features.
public class GenerationSettings {
    public long seed = RandomGenerator.getDefault().nextLong(); // random unless the user sets one
    public final WorldSetting world = new WorldSetting();
    public final List<Feature> features = new ArrayList<>();

    // Backs the "new feature" button.
    public Feature addFeature(FeatureType type) {
        Feature feature = type.create();
        features.add(feature);
        return feature;
    }

    public void removeFeature(Feature feature) {
        features.remove(feature);
    }

    public void replaceWith(GenerationSettings other) {
        this.seed = other.seed;
        world.copyValuesFrom(other.world);
        world.island.copyValuesFrom(other.world.island);
        features.clear();
        features.addAll(other.features);
    }

    // TODO: reorder features, etc. (for the UI)
}
