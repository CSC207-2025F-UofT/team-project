package com.terrain.use_case.set_seed;

import com.terrain.use_case.apply_features.GenerationSettings;

public class SetSeedInteractor implements SetSeedInputBoundary {
    public void execute(long seed, GenerationSettings settings) {
        settings.seed = seed;
    }
}
