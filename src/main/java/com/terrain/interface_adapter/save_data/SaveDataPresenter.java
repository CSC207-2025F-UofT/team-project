package com.terrain.interface_adapter.save_data;

import com.terrain.use_case.save_data.SaveDataOutputBoundary;

public class SaveDataPresenter implements SaveDataOutputBoundary {
    private final SaveDataViewModel saveDataViewModel;

    public SaveDataPresenter(SaveDataViewModel saveDataViewModel) {
        this.saveDataViewModel = saveDataViewModel;
    }

    @Override
    public void prepareSaveView(String saveMessage) {
        saveDataViewModel.displayMessage(saveMessage);
    }

    @Override
    public void prepareLoadView(String loadMessage) {
        saveDataViewModel.displayMessage(loadMessage);
    }
}
