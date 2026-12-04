package com.terrain.data_access;

import com.terrain.entity.model.TerrainMap;
import com.terrain.use_case.generate_terrain.GenerateTerrainDataAccessInterface;
import com.terrain.use_case.save_data.SaveDataTerrainAccessInterface;
import com.terrain.use_case.terrain_cleanup.TerrainCleanupDataAccessInterface;

/**
 * Holds the terrain currently being worked on, in memory, so every use case sees the same map.
 * File saving and loading is a separate concern (see TerrainBinaryStorage).
 */
public class InMemoryTerrainDataAccess implements TerrainCleanupDataAccessInterface, SaveDataTerrainAccessInterface,
        GenerateTerrainDataAccessInterface {
    private TerrainMap terrain;

    /**
     * Replaces the current terrain.
     *
     * @param terrain the new terrain
     */
    public void setTerrain(TerrainMap terrain) {
        this.terrain = terrain;
    }

    @Override
    public void saveGeneratedTerrain(TerrainMap map) {
        this.terrain = map;
    }

    @Override
    public boolean hasTerrain() {
        return terrain != null;
    }

    @Override
    public TerrainMap getTerrain() {
        return terrain;
    }

    @Override
    public void saveCleanedTerrain(TerrainMap map) {
        this.terrain = map;
    }
}
