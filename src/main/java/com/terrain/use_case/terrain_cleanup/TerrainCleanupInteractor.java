package com.terrain.use_case.terrain_cleanup;

import com.terrain.entity.model.TerrainMap;
import com.terrain.entity.model.TerrainRules;
import com.terrain.entity.model.Tile;
import com.terrain.entity.model.TileType;

/**
 * Finalizes the current terrain: gives every tile one final type and removes features that
 * break the realism rules (trees in water, trees above the tree line).
 */
public class TerrainCleanupInteractor implements TerrainCleanupInputBoundary {
    private final TerrainCleanupDataAccessInterface dataAccess;
    private final TerrainCleanupOutputDataBoundary presenter;

    public TerrainCleanupInteractor(TerrainCleanupDataAccessInterface dataAccess,
                                    TerrainCleanupOutputDataBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(TerrainCleanupInputData inputData) {
        if (!dataAccess.hasTerrain()) {
            presenter.prepareFailView("There is no terrain to clean up. Generate a terrain first.");
            return;
        }
        // Trees grow between the top of the sand band and the tree line, so a lower tree line leaves no room for any.
        if (inputData.getTreeLine() <= inputData.getSeaLevel() + TerrainRules.SAND_HEIGHT) {
            presenter.prepareFailView("The tree line must be more than " + TerrainRules.SAND_HEIGHT
                    + " above sea level, or no trees can grow.");
            return;
        }
        if (inputData.getSnowLine() < inputData.getTreeLine()) { // If the user sets the snowline too low (not specific placement of trees or snow)
            presenter.prepareFailView("The snow line cannot be below the tree line.");
            return;
        }

        TerrainMap map = dataAccess.getTerrain();
        TerrainRules rules = new TerrainRules(inputData.getSeaLevel(), inputData.getTreeLine(),
                inputData.getSnowLine(), seaTypeOf(map));
        String[][] finalTypes = new String[map.getWidth()][map.getHeight()];
        double[][] elevations = new double[map.getWidth()][map.getHeight()];
        int treesRemovedFromWater = 0;
        int treesRemovedAboveTreeLine = 0;

        for (int x = 0; x < map.getWidth(); x++) { // Most subject to change under new logic
            for (int y = 0; y < map.getHeight(); y++) {
                Tile tile = map.getTile(x, y);
                TileType finalType = rules.classify(tile);
                if (rules.hasTrees(tile) && !rules.allowsTrees(tile)) {
                    if (rules.isUnderwater(tile)) {
                        treesRemovedFromWater++;
                    } else if (rules.isAboveTreeLine(tile)) {
                        treesRemovedAboveTreeLine++;
                    }
                }
                // The original type is preserved; the rules' decision is recorded separately.
                tile.setFinalType(finalType);
                finalTypes[x][y] = finalType.name();
                elevations[x][y] = tile.getElevation();
            }
        }

        dataAccess.saveCleanedTerrain(map);
        presenter.prepareSuccessView(new TerrainCleanupOutputData(
                finalTypes, elevations, treesRemovedFromWater, treesRemovedAboveTreeLine));
    }

    /**
     * The map has an ocean if the generator marked any tile as OCEAN; then everything below sea level is ocean,
     * including tiles a feature (forest, lake, river mouth, ...) painted over. Otherwise low water is WATER.
     */
    private static TileType seaTypeOf(TerrainMap map) {
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                if (map.getTile(x, y).getType() == TileType.OCEAN) {
                    return TileType.OCEAN;
                }
            }
        }
        return TileType.WATER;
    }
}
