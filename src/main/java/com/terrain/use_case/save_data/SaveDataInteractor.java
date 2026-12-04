package com.terrain.use_case.save_data;

import com.terrain.entity.model.TerrainMap;

import java.io.File;
import java.io.IOException;

public class SaveDataInteractor implements SaveDataInputBoundary{
    private final DataAccessInterface dataAccess;
    private final SaveDataTerrainAccessInterface terrainAccess;
    private final SaveDataOutputBoundary saveDataPresenter;

    public SaveDataInteractor(DataAccessInterface dataAccess, SaveDataTerrainAccessInterface terrainAccess,
                              SaveDataOutputBoundary saveDataPresenter) {
        this.dataAccess = dataAccess;
        this.terrainAccess = terrainAccess;
        this.saveDataPresenter = saveDataPresenter;
    }

    // SaveDataInputBoundary methods, called by controller on save/load
    @Override
    public void save(File file) {
        if (!terrainAccess.hasTerrain()) {
            saveDataPresenter.prepareSaveView("There is no terrain to save. Generate a terrain first.");
            return;
        }
        try {
            dataAccess.save(terrainAccess.getTerrain(), file);
            saveDataPresenter.prepareSaveView("File saved successfully");
        } catch (IOException e) {
            saveDataPresenter.prepareSaveView("Error while saving TerrainMap: " + e.getMessage());
        }
    }

    @Override
    public void load(File file) {
        try {
            TerrainMap loaded = dataAccess.load(file);
            terrainAccess.setTerrain(loaded);
            saveDataPresenter.prepareLoadView("File loaded successfully");
        } catch (IOException e) {
            saveDataPresenter.prepareLoadView("Error while loading TerrainMap: " + e.getMessage());
        }
    }
}
