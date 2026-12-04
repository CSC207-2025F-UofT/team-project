package com.terrain.interface_adapter.apply_features;

import com.terrain.use_case.apply_features.ApplyFeaturesOutputBoundary;
import com.terrain.use_case.apply_features.ApplyFeaturesOutputData;

// passes new features to view
public class ApplyFeaturesPresenter implements ApplyFeaturesOutputBoundary {
    private final ApplyFeaturesViewModel viewModel;

    public ApplyFeaturesPresenter(ApplyFeaturesViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareFeatureAddedView(ApplyFeaturesOutputData outputData) {
        viewModel.setAddedFeature(outputData.getFeature());
        viewModel.firePropertyChanged(ApplyFeaturesViewModel.FEATURE_ADDED);
    }
}
