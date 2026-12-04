package com.terrain.interface_adapter;

import com.terrain.use_case.apply_features.Feature;
import com.terrain.use_case.apply_features.FeatureType;
import com.terrain.use_case.apply_features.GenerationSettings;
import com.terrain.view.SettingsPanel;

// Connects the feature/world settings UI to the shared settings. Generation itself is the generate_terrain use case.
public class Controller {
    private final GenerationSettings settings;
    private final SettingsPanel settingsPanel;

    public Controller(GenerationSettings settings, SettingsPanel settingsPanel) {
        this.settings = settings;
        this.settingsPanel = settingsPanel;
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
}
