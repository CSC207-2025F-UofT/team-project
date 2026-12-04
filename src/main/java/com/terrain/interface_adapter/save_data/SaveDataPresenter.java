package com.terrain.interface_adapter.save_data;

import com.terrain.use_case.apply_features.GenerationSettings;
import com.terrain.use_case.save_data.SaveDataOutputBoundary;

import java.util.List;

public class SaveDataPresenter implements SaveDataOutputBoundary {
    private final SaveDataViewModel saveDataViewModel;
    private final GenerationSettings settings;

    public SaveDataPresenter(SaveDataViewModel saveDataViewModel, GenerationSettings settings) {
        this.saveDataViewModel = saveDataViewModel;
        this.settings = settings;
    }

    @Override
    public void prepareSaveView(String saveMessage) {
        saveDataViewModel.displayMessage(saveMessage);
    }

    @Override
    public void prepareLoadView(String loadMessage) {
        saveDataViewModel.setLoaded(settings.world, List.copyOf(settings.features), settings.seed);
        saveDataViewModel.displayMessage(loadMessage);
        saveDataViewModel.firePropertyChanged(SaveDataViewModel.LOADED);
    }
}
