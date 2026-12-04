package com.terrain.entity.model;

public class TerrainMap {
    private final int width;
    private final int height;
    private double maxElevation;
    private double minElevation;
    private final Tile[][] tiles;

    public TerrainMap(int width, int height) {
        this.width = width;
        this.height = height;

        // Initialize the tiles array with default Tile objects
        tiles = new Tile[width][height];

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                tiles[x][y] = new Tile();
            }
        }
    }

    public boolean tileInBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public Tile getTile(int x, int y) {
        if(!tileInBounds(x, y)) {
            throw new IndexOutOfBoundsException("Tile coordinates out of bounds: (" + x + ", " + y + ")");
        }
        return tiles[x][y];
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    // finds the min and max elevation values in the map, for use in color mapping
    public void getElevationBounds() {
        maxElevation = 0;
        minElevation = 0;
        for(int x = 0; x < width; x++) {
            for(int y = 0; y < height; y++) {
                double elevation = tiles[x][y].getElevation();
                if (x == 0 && y == 0) {
                    maxElevation = elevation;
                    minElevation = elevation;
                }
                if(elevation > maxElevation) {
                    maxElevation = elevation;
                }
                if(elevation < minElevation) {
                    minElevation = elevation;
                }
            }
        }
    }
}