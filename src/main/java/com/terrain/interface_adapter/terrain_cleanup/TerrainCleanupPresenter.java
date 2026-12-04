package com.terrain.interface_adapter.terrain_cleanup;

import com.terrain.interface_adapter.ColorPalette;
import com.terrain.use_case.terrain_cleanup.TerrainCleanupOutputData;
import com.terrain.use_case.terrain_cleanup.TerrainCleanupOutputDataBoundary;

/**
 * Turns the cleanup result into display-ready colours and messages in the view model.
 */
public class TerrainCleanupPresenter implements TerrainCleanupOutputDataBoundary {
    private final TerrainCleanupViewModel viewModel;

    public TerrainCleanupPresenter(TerrainCleanupViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(TerrainCleanupOutputData outputData) {
        viewModel.setColors(ColorPalette.colorGrid(outputData.getFinalTypes(), outputData.getElevations()));
        viewModel.setSummary(outputData.getTreesRemovedFromWater() + " trees removed from water, "
                + outputData.getTreesRemovedAboveTreeLine() + " removed above the tree line");
        viewModel.setError("");
        viewModel.firePropertyChanged(TerrainCleanupViewModel.CLEANED);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setError(errorMessage);
        viewModel.firePropertyChanged(TerrainCleanupViewModel.ERROR);
    }
}
