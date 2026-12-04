package com.terrain.data_access;

import com.terrain.entity.model.TerrainMap;
import com.terrain.use_case.save_data.SaveDataTerrainAccessInterface;
import com.terrain.use_case.terrain_cleanup.TerrainCleanupDataAccessInterface;

/**
 * Holds the terrain currently being worked on, in memory, so every use case sees the same map.
 * File saving and loading is a separate concern (see TerrainBinaryStorage).
 * When generation gets its own interactor, this class should also implement that use case's
 * data access interface, and the generate interactor should store the new map through it.
 */
public class InMemoryTerrainDataAccess implements TerrainCleanupDataAccessInterface, SaveDataTerrainAccessInterface {
    private TerrainMap terrain;

    /**
     * Replaces the current terrain.
     * TEMPORARY: called directly by the legacy Controller after generation, until generation
     * has its own interactor and data access interface.
     *
     * @param terrain the newly generated terrain
     */
    public void setTerrain(TerrainMap terrain) {
        this.terrain = terrain;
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
