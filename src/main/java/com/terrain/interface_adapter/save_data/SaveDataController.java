package com.terrain.interface_adapter.save_data;

import com.terrain.use_case.apply_features.GenerationSettings;
import com.terrain.use_case.save_data.SaveDataInputBoundary;

import java.io.File;

public class SaveDataController {
    private final SaveDataInputBoundary saveDataInteractor;
    private final GenerationSettings settings;

    public SaveDataController(SaveDataInputBoundary saveDataInteractor, GenerationSettings settings) {
        this.saveDataInteractor = saveDataInteractor;
        this.settings = settings;
    }

    public void onSave(File file) {
        saveDataInteractor.save(file);
    }

    public void onLoad(File file) {
        saveDataInteractor.load(settings, file);
    }
}
