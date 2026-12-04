package com.terrain.use_case.generate_terrain;

import com.terrain.entity.model.TerrainMap;

public interface GenerateTerrainDataAccessInterface {
    // saves the generated terrain map to the data access layer
    void saveGeneratedTerrain(TerrainMap map);
}
