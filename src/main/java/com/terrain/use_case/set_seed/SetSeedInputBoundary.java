package com.terrain.use_case.set_seed;

import com.terrain.use_case.apply_features.GenerationSettings;

public interface SetSeedInputBoundary {
    void execute(long seed, GenerationSettings settings);
}
