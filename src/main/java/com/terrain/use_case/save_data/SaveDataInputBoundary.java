package com.terrain.use_case.save_data;

import com.terrain.use_case.apply_features.GenerationSettings;

import java.io.File;

// input boundary for save data use case
public interface SaveDataInputBoundary {
    void save(File file);

    void load(GenerationSettings oldSettings, File file);
}
