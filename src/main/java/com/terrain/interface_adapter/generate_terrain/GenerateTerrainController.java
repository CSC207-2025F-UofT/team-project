package com.terrain.interface_adapter.generate_terrain;

import com.terrain.use_case.apply_features.GenerationSettings;
import com.terrain.use_case.generate_terrain.GenerateTerrainInputBoundary;
import com.terrain.use_case.generate_terrain.GenerateTerrainInputData;

// whats called when generate button is pressed, passes around data
public class GenerateTerrainController {
    private final GenerateTerrainInputBoundary generateTerrainInteractor;
    private final GenerationSettings settings;

    public GenerateTerrainController(GenerateTerrainInputBoundary generateTerrainInteractor,
                                     GenerationSettings settings) {
        this.generateTerrainInteractor = generateTerrainInteractor;
        this.settings = settings;
    }

    // "Generate" button.
    public void execute() {
        generateTerrainInteractor.execute(new GenerateTerrainInputData(settings));
    }
}
