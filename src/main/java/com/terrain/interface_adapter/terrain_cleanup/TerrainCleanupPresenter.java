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
        String[][] types = outputData.getFinalTypes();
        double[][] elevations = outputData.getElevations();
        int width = types.length;
        int height = width == 0 ? 0 : types[0].length;

        double min = Double.POSITIVE_INFINITY;
        double max = Double.NEGATIVE_INFINITY;
        for (double[] column : elevations) {
            for (double elevation : column) {
                min = Math.min(min, elevation);
                max = Math.max(max, elevation);
            }
        }

        ColorPalette.Rgb[][] colors = new ColorPalette.Rgb[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                colors[x][y] = ColorPalette.colorAt(types[x][y], elevations[x][y], min, max);
            }
        }

        viewModel.setColors(colors);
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
