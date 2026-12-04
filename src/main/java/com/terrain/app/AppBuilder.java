package com.terrain.app;

import com.terrain.data_access.InMemoryTerrainDataAccess;
import com.terrain.data_access.TerrainBinaryStorage;
import com.terrain.interface_adapter.set_seed.SetSeedController;
import com.terrain.use_case.apply_features.GenerationSettings;
import com.terrain.interface_adapter.apply_features.ApplyFeaturesController;
import com.terrain.interface_adapter.apply_features.ApplyFeaturesPresenter;
import com.terrain.interface_adapter.apply_features.ApplyFeaturesViewModel;
import com.terrain.interface_adapter.generate_terrain.GenerateTerrainController;
import com.terrain.interface_adapter.generate_terrain.GenerateTerrainPresenter;
import com.terrain.interface_adapter.generate_terrain.GenerateTerrainViewModel;
import com.terrain.interface_adapter.save_data.SaveDataController;
import com.terrain.interface_adapter.save_data.SaveDataPresenter;
import com.terrain.interface_adapter.save_data.SaveDataViewModel;
import com.terrain.interface_adapter.terrain_cleanup.TerrainCleanupController;
import com.terrain.interface_adapter.terrain_cleanup.TerrainCleanupPresenter;
import com.terrain.interface_adapter.terrain_cleanup.TerrainCleanupViewModel;
import com.terrain.use_case.apply_features.ApplyFeaturesInteractor;
import com.terrain.use_case.generate_terrain.GenerateTerrainInteractor;
import com.terrain.use_case.save_data.SaveDataInteractor;
import com.terrain.use_case.set_seed.SetSeedInteractor;
import com.terrain.use_case.terrain_cleanup.TerrainCleanupInteractor;
import com.terrain.view.MainView;
import com.terrain.view.MapView;
import com.terrain.view.SettingsPanel;

// creates every object in the app and connects them.
public class AppBuilder {
    // TEMPORARY: no UI inputs for these yet. With the default world settings, land is roughly 60-190 high.
    private static final double TREE_LINE = 150;
    private static final double SNOW_LINE = 175;

    public MainView build() {
        SettingsPanel settingsPanel = new SettingsPanel();
        MapView mapView = new MapView();

        // Shared state: one set of settings, and one place that holds the current terrain.
        GenerationSettings settings = new GenerationSettings();
        InMemoryTerrainDataAccess currentTerrain = new InMemoryTerrainDataAccess();

        // create the apply features use case and connect it to the view
        ApplyFeaturesViewModel applyFeaturesViewModel = new ApplyFeaturesViewModel();
        ApplyFeaturesPresenter applyFeaturesPresenter = new ApplyFeaturesPresenter(applyFeaturesViewModel);
        ApplyFeaturesInteractor applyFeaturesInteractor = new ApplyFeaturesInteractor(settings, applyFeaturesPresenter);
        ApplyFeaturesController applyFeaturesController = new ApplyFeaturesController(applyFeaturesInteractor);
        settingsPanel.setOnAddFeature(applyFeaturesController::onNewFeature);
        settingsPanel.setOnRemoveFeature(applyFeaturesController::onRemoveFeature);
        settingsPanel.setOnWorldChanged(applyFeaturesController::onWorldSizeChanged);
        settingsPanel.setWorldSettings(settings.world);

        // create the generate terrain use case and connect it to the view
        GenerateTerrainViewModel generateViewModel = new GenerateTerrainViewModel();
        GenerateTerrainPresenter generatePresenter = new GenerateTerrainPresenter(generateViewModel);
        GenerateTerrainInteractor generateInteractor = new GenerateTerrainInteractor(currentTerrain, generatePresenter);
        GenerateTerrainController generateController = new GenerateTerrainController(generateInteractor, settings);
        settingsPanel.setOnGenerate(generateController::execute);

        // create the save data use case and connect it to the view
        TerrainBinaryStorage dataAccess = new TerrainBinaryStorage();
        SaveDataViewModel saveDataViewModel = new SaveDataViewModel();
        SaveDataPresenter saveDataPresenter = new SaveDataPresenter(saveDataViewModel, settings);
        SaveDataInteractor saveDataInteractor = new SaveDataInteractor(dataAccess, settings, saveDataPresenter);
        SaveDataController saveDataController = new SaveDataController(saveDataInteractor, settings);
        settingsPanel.setOnSave(saveDataController::onSave);
        settingsPanel.setOnLoad(saveDataController::onLoad);

        // create the set seed use case and connect it to the view
        settingsPanel.setSeed(settings.seed);
        SetSeedInteractor setSeedInteractor = new SetSeedInteractor();
        SetSeedController setSeedController = new SetSeedController(setSeedInteractor, settings);
        settingsPanel.setOnSeedChanged(setSeedController::onChangeSeed);

        // create the terrain cleanup use case and connect it to the view
        TerrainCleanupViewModel cleanupViewModel = new TerrainCleanupViewModel();
        TerrainCleanupPresenter cleanupPresenter = new TerrainCleanupPresenter(cleanupViewModel);
        TerrainCleanupInteractor cleanupInteractor = new TerrainCleanupInteractor(currentTerrain, cleanupPresenter);
        TerrainCleanupController cleanupController = new TerrainCleanupController(cleanupInteractor);
        settingsPanel.setOnCleanup(() -> cleanupController.execute(
                settings.world.seaLevel.getValue(), TREE_LINE, SNOW_LINE));

        // returns the main view to main, which will display it in a window
        return new MainView(settingsPanel, mapView, cleanupViewModel, saveDataViewModel,
                generateViewModel, applyFeaturesViewModel);
    }
}
