package com.terrain.use_case.save_data;

import com.terrain.entity.model.TerrainMap;
import com.terrain.use_case.apply_features.GenerationSettings;

import java.io.File;
import java.io.IOException;

public class SaveDataInteractor implements SaveDataInputBoundary{
    private final DataAccessInterface dataAccess;
    public final GenerationSettings settings;
    private final SaveDataOutputBoundary saveDataPresenter;

    public SaveDataInteractor(DataAccessInterface dataAccess, GenerationSettings settings,
                              SaveDataOutputBoundary saveDataPresenter) {
        this.dataAccess = dataAccess;
        this.settings = settings;
        this.saveDataPresenter = saveDataPresenter;
    }

    // SaveDataInputBoundary methods, called by controller on save/load
    @Override
    public void save(File file) {
        try {
            dataAccess.save(settings, file);
            saveDataPresenter.prepareSaveView("File saved successfully");
        } catch (IOException e) {
            saveDataPresenter.prepareSaveView("Error while saving TerrainMap: " + e.getMessage());
        }
    }

    @Override
    public void load(GenerationSettings oldSettings, File file) {
        try {
            GenerationSettings loaded = dataAccess.load(file);
            oldSettings.replaceWith(loaded);
            saveDataPresenter.prepareLoadView("File loaded successfully");
        } catch (IOException e) {
            saveDataPresenter.prepareLoadView("Error while loading TerrainMap: " + e.getMessage());
        }
    }
}
