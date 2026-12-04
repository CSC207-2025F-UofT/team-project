package com.terrain.use_case.save_data;

import com.terrain.entity.model.TerrainMap;
import com.terrain.use_case.apply_features.GenerationSettings;

import java.io.File;
import java.io.IOException;

public interface DataAccessInterface {
    void save(GenerationSettings settings, File file) throws IOException;
    GenerationSettings load(File file) throws IOException;
}
