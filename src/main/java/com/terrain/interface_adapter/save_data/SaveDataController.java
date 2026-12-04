package com.terrain.interface_adapter.save_data;

import com.terrain.use_case.save_data.SaveDataInputBoundary;

import java.io.File;

public class SaveDataController {
    private final SaveDataInputBoundary saveDataInteractor;

    public SaveDataController(SaveDataInputBoundary saveDataInteractor) {
        this.saveDataInteractor = saveDataInteractor;
    }

    public void onSave(File file) {
        saveDataInteractor.save(file);
    }

    public void onLoad(File file) {
        saveDataInteractor.load(file);
    }
}
