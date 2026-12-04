package com.terrain.use_case.generate_terrain;

// kind of a box to put the output data in so we can pass it to the presenter
public class GenerateTerrainOutputData {
    private final String[][] tileTypes; // TileType names
    private final double[][] elevations;

    public GenerateTerrainOutputData(String[][] tileTypes, double[][] elevations) {
        this.tileTypes = tileTypes;
        this.elevations = elevations;
    }

    public String[][] getTileTypes() {
        return tileTypes;
    }

    public double[][] getElevations() {
        return elevations;
    }
}
