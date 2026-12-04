package com.terrain.use_case.save_data;

import java.io.File;

// input boundary for save data use case
public interface SaveDataInputBoundary {
    void save(File file);

    void load(File file);
}
