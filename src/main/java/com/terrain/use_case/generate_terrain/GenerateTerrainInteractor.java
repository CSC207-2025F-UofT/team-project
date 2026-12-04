package com.terrain.use_case.generate_terrain;

import com.terrain.entity.model.TerrainMap;

public class GenerateTerrainInteractor implements GenerateTerrainInputBoundary {
    private final GenerateTerrainDataAccessInterface dataAccess;
    private final GenerateTerrainOutputBoundary presenter;
    private final TerrainGenerator generator = new TerrainGenerator();

    public GenerateTerrainInteractor(GenerateTerrainDataAccessInterface dataAccess,
                                     GenerateTerrainOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    // actually gen terrain
    @Override
    public void execute(GenerateTerrainInputData inputData) {
        generator.generate(inputData.getSettings());
        TerrainMap map = generator.map;
        dataAccess.saveGeneratedTerrain(map);

        String[][] types = new String[map.getWidth()][map.getHeight()];
        double[][] elevations = new double[map.getWidth()][map.getHeight()];
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                types[x][y] = map.getTile(x, y).getType().name();
                elevations[x][y] = map.getTile(x, y).getElevation();
            }
        }
        presenter.prepareSuccessView(new GenerateTerrainOutputData(types, elevations));
    }
}
