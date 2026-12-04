package com.terrain.interface_adapter;

import com.terrain.data_access.InMemoryTerrainDataAccess;
import com.terrain.use_case.apply_features.Feature;
import com.terrain.use_case.apply_features.FeatureType;
import com.terrain.use_case.apply_features.GenerationSettings;
import com.terrain.generation.TerrainGenerator;
import com.terrain.view.MapView;
import com.terrain.view.SettingsPanel;

// Connects the UI to generation.
public class Controller {
    private final GenerationSettings settings;
    private final TerrainGenerator generator = new TerrainGenerator();
    private final InMemoryTerrainDataAccess currentTerrain;
    private final SettingsPanel settingsPanel;
    private final MapView mapView;

    public Controller(GenerationSettings settings, InMemoryTerrainDataAccess currentTerrain,
                      SettingsPanel settingsPanel, MapView mapView) {
        this.settings = settings;
        this.currentTerrain = currentTerrain;
        this.settingsPanel = settingsPanel;
        this.mapView = mapView;
        settingsPanel.setWorldSettings(settings.world);
        settingsPanel.setOnWorldChanged(this::onWorldSizeChanged);
    }

    // "New feature" button.
    public void onNewFeature(FeatureType type) {
        var feature = settings.addFeature(type);
        // Not sure if this is the best place for setMapSize.
        feature.setMapSize(settings.world.mapWidth(), settings.world.mapHeight());
        settingsPanel.addFeatureSection(feature);
    }

    public void onRemoveFeature(Feature feature) {
        settings.removeFeature(feature);
    }

    // Call after the world dimensions change so existing coordinate parameters clamp immediately.
    public void onWorldSizeChanged() {
        settings.features.forEach(feature -> feature.setMapSize(settings.world.mapWidth(), settings.world.mapHeight()));
    }

    // "Generate" button.
    public void onGenerate() {
        generator.generate(settings);
        // TEMPORARY bridge so other use cases (e.g. terrain cleanup) can reach the current map.
        // Remove when generation has its own interactor that stores the map through a data access interface.
        currentTerrain.setTerrain(generator.map);
        mapView.display(generator.map);
    }
}
