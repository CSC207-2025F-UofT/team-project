package com.terrain.use_case.generate_terrain;

import com.terrain.use_case.apply_features.GenerationSettings;

// passing the input data to the interactor, which will generate the terrain from it
public class GenerateTerrainInputData {
    private final GenerationSettings settings;

    public GenerateTerrainInputData(GenerationSettings settings) {
        this.settings = settings;
    }

    public GenerationSettings getSettings() {
        return settings;
    }
}
