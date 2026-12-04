package com.terrain.interface_adapter.generate_terrain;

import com.terrain.interface_adapter.ColorPalette;
import com.terrain.use_case.generate_terrain.GenerateTerrainOutputBoundary;
import com.terrain.use_case.generate_terrain.GenerateTerrainOutputData;

// sends the output of the generate terrain use case to the view model
public class GenerateTerrainPresenter implements GenerateTerrainOutputBoundary {
    private final GenerateTerrainViewModel viewModel;

    public GenerateTerrainPresenter(GenerateTerrainViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(GenerateTerrainOutputData outputData) {
        viewModel.setColors(ColorPalette.colorGrid(outputData.getTileTypes(), outputData.getElevations()));
        viewModel.firePropertyChanged(GenerateTerrainViewModel.GENERATED);
    }
}
