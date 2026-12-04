package com.terrain.use_case.terrain_cleanup;

/**
 * Result of a successful cleanup: the final type and elevation of every tile, plus how many conflicts were resolved.
 */
public class TerrainCleanupOutputData {
    private final String[][] finalTypes; // TileType names
    private final double[][] elevations;
    private final int treesRemovedFromWater; // Subject to change
    private final int treesRemovedAboveTreeLine; // Subject to change
    // May also consider outputing an actual TerrainMap object (TBD)

    public TerrainCleanupOutputData(String[][] finalTypes, double[][] elevations, int treesRemovedFromWater,
                                    int treesRemovedAboveTreeLine) {
        this.finalTypes = finalTypes;
        this.elevations = elevations;
        this.treesRemovedFromWater = treesRemovedFromWater;
        this.treesRemovedAboveTreeLine = treesRemovedAboveTreeLine;
    }

    /** Indexed [x][y], matching TerrainMap. */
    public String[][] getFinalTypes() {
        return finalTypes;
    }

    /** Indexed [x][y], matching TerrainMap. Needed to shade each tile type by height. */
    public double[][] getElevations() {
        return elevations;
    }

    public int getTreesRemovedFromWater() {
        return treesRemovedFromWater;
    }

    public int getTreesRemovedAboveTreeLine() {
        return treesRemovedAboveTreeLine;
    }
}
