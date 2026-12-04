package com.terrain.use_case.save_data;

import com.terrain.entity.model.TerrainMap;

// interface for accessing the current terrain map, so it can be saved to a file
public interface SaveDataTerrainAccessInterface {
    boolean hasTerrain();

    TerrainMap getTerrain();

    void setTerrain(TerrainMap terrain);
}
