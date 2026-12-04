package com.terrain.interface_adapter.set_seed;

import com.terrain.use_case.apply_features.GenerationSettings;
import com.terrain.use_case.set_seed.SetSeedInputBoundary;
import com.terrain.use_case.set_seed.SetSeedOutputBoundary;

public class SetSeedController {
    private final SetSeedInputBoundary setSeedInteractor;
    private final GenerationSettings settings;

    public SetSeedController(SetSeedInputBoundary setSeedInteractor, GenerationSettings settings) {
        this.setSeedInteractor = setSeedInteractor;
        this.settings = settings;
    }

    public void onChangeSeed(long seed) {
        setSeedInteractor.execute(seed, settings);
    }
}
