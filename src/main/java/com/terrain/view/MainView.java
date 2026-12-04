package com.terrain.view;

import com.terrain.interface_adapter.apply_features.ApplyFeaturesViewModel;
import com.terrain.interface_adapter.generate_terrain.GenerateTerrainViewModel;
import com.terrain.interface_adapter.save_data.SaveDataViewModel;
import com.terrain.interface_adapter.terrain_cleanup.TerrainCleanupViewModel;
import com.terrain.use_case.apply_features.Feature;
import javafx.scene.control.Alert;
import javafx.scene.control.SplitPane;

// main application window and layout, created by app.AppBuilder
public class MainView extends SplitPane {
    private final SettingsPanel settingsPanel;
    private final MapView mapView;

    public MainView(SettingsPanel settingsPanel, MapView mapView, TerrainCleanupViewModel cleanupViewModel,
                    SaveDataViewModel saveDataViewModel, GenerateTerrainViewModel generateViewModel,
                    ApplyFeaturesViewModel applyFeaturesViewModel) {
        this.settingsPanel = settingsPanel;
        this.mapView = mapView;

        // connect the cleanup view model to the map view and settings panel
        cleanupViewModel.addPropertyChangeListener(evt -> {
            if (TerrainCleanupViewModel.CLEANED.equals(evt.getPropertyName())) {
                mapView.displayColors(cleanupViewModel.getColors());
                settingsPanel.setCleanupStatus(cleanupViewModel.getSummary());
            } else if (TerrainCleanupViewModel.ERROR.equals(evt.getPropertyName())) {
                settingsPanel.setCleanupStatus("");
                new Alert(Alert.AlertType.ERROR, cleanupViewModel.getError()).showAndWait();
            }
        });

        applyFeaturesViewModel.addPropertyChangeListener(evt -> {
            if (ApplyFeaturesViewModel.FEATURE_ADDED.equals(evt.getPropertyName())) {
                settingsPanel.addFeatureSection(applyFeaturesViewModel.getAddedFeature());
            }
        });

        generateViewModel.addPropertyChangeListener(evt -> {
            if (GenerateTerrainViewModel.GENERATED.equals(evt.getPropertyName())) {
                mapView.display(generateViewModel.getColors());
            }
        });

        saveDataViewModel.addPropertyChangeListener(evt -> {
            String name = evt.getPropertyName();
            if (SaveDataViewModel.LOADED.equals(name)) {
                settingsPanel.refresh(saveDataViewModel.getWorld(), saveDataViewModel.getFeatures());
                settingsPanel.setSeed(saveDataViewModel.getSeed());
            } else {
                new Alert(Alert.AlertType.INFORMATION, saveDataViewModel.getMessage()).showAndWait();
            }
        });

        // implicit SplitPane.getItems() ...
        getItems().addAll(settingsPanel, mapView);
        setDividerPositions(0.25);
    }
}
