package com.terrain.use_case.save_data;

public interface SaveDataOutputBoundary {
    void prepareSaveView(String saveMessage);
    void prepareLoadView(String loadMessage);
}
