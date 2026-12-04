package com.terrain.view;

import com.terrain.data_access.InMemoryTerrainDataAccess;
import com.terrain.data_access.TerrainBinaryStorage;
import com.terrain.entity.model.GenerationSettings;
import com.terrain.interface_adapter.Controller;

import com.terrain.interface_adapter.save_data.SaveDataController;
import com.terrain.interface_adapter.save_data.SaveDataPresenter;
import com.terrain.interface_adapter.save_data.SaveDataViewModel;
import com.terrain.interface_adapter.terrain_cleanup.TerrainCleanupController;
import com.terrain.interface_adapter.terrain_cleanup.TerrainCleanupPresenter;
import com.terrain.interface_adapter.terrain_cleanup.TerrainCleanupViewModel;
import com.terrain.use_case.save_data.SaveDataInteractor;
import com.terrain.use_case.terrain_cleanup.TerrainCleanupInteractor;
import javafx.scene.control.Alert;
import javafx.scene.control.SplitPane;

// Main application window and layout
public class MainView extends SplitPane {
    // TEMPORARY: no UI inputs for these yet. With the default world settings, land is roughly 60-190 high.
    private static final double TREE_LINE = 150;
    private static final double SNOW_LINE = 175;

    private final SettingsPanel settingsPanel;
    private final MapView mapView;

    public MainView() {
        this.settingsPanel = new SettingsPanel();
        this.mapView = new MapView();

        // Shared state: one set of settings, and one place that holds the current terrain.
        GenerationSettings settings = new GenerationSettings();
        InMemoryTerrainDataAccess currentTerrain = new InMemoryTerrainDataAccess();

        Controller controller = new Controller(settings, currentTerrain, settingsPanel, mapView);
        settingsPanel.setOnAddFeature(controller::onNewFeature);
        settingsPanel.setOnRemoveFeature(controller::onRemoveFeature);
        settingsPanel.setOnGenerate(controller::onGenerate);

        TerrainBinaryStorage dataAccess = new TerrainBinaryStorage();
        SaveDataViewModel saveDataViewModel = new SaveDataViewModel();
        SaveDataPresenter saveDataPresenter = new SaveDataPresenter(saveDataViewModel);
        SaveDataInteractor saveDataInteractor = new SaveDataInteractor(dataAccess, saveDataPresenter);
        SaveDataController saveDataController = new SaveDataController(saveDataInteractor, settings);
        settingsPanel.setOnSave(saveDataController::onSave);

        TerrainCleanupViewModel cleanupViewModel = new TerrainCleanupViewModel();
        TerrainCleanupPresenter cleanupPresenter = new TerrainCleanupPresenter(cleanupViewModel);
        TerrainCleanupInteractor cleanupInteractor = new TerrainCleanupInteractor(currentTerrain, cleanupPresenter);
        TerrainCleanupController cleanupController = new TerrainCleanupController(cleanupInteractor);
        settingsPanel.setOnCleanup(() -> cleanupController.execute(
                settings.world.seaLevel.getValue(), TREE_LINE, SNOW_LINE));

        cleanupViewModel.addPropertyChangeListener(evt -> {
            if (TerrainCleanupViewModel.CLEANED.equals(evt.getPropertyName())) {
                mapView.displayColors(cleanupViewModel.getColors());
                settingsPanel.setCleanupStatus(cleanupViewModel.getSummary());
            } else if (TerrainCleanupViewModel.ERROR.equals(evt.getPropertyName())) {
                settingsPanel.setCleanupStatus("");
                new Alert(Alert.AlertType.ERROR, cleanupViewModel.getError()).showAndWait();
            }
        });

        // implicit SplitPane.getItems() ...
        getItems().addAll(settingsPanel, mapView);
        setDividerPositions(0.25);
    }
}
