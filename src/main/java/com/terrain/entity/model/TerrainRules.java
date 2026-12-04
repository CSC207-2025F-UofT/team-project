package com.terrain.entity.model;

/**
 * Realism rules for a finished terrain: which type a tile should end up as, and where trees may grow.
 * A tile keeps the type a feature gave it unless that type breaks a rule. Tiles with no feature type
 * (the generator's GRASS or OCEAN) fall back to elevation bands, from low to high: sea (OCEAN or WATER), SAND, GRASS,
 * STONE (at or above the tree line), SNOW (at or above the snow line).
 * TO BE EDITED A GOOD AMOUNT
 * Note that if it is decided to be multiple tiletypes per tile, final typing will need to resolve between them (so have that logic)
 */
public class TerrainRules {
    /** How far above sea level the sand extends. */
    public static final double SAND_HEIGHT = 2.0; // TODO decide if this should be a parameter instead (also need to make sure this stays adjacent to river)

    private final double seaLevel;
    private final double treeLine;
    private final double snowLine;
    private final TileType seaType; // what anything at or below sea level becomes (OCEAN or WATER)

    /**
     * @param seaType the final type of every tile at or below sea level: OCEAN when the map has an ocean,
     *                otherwise WATER
     */
    public TerrainRules(double seaLevel, double treeLine, double snowLine, TileType seaType) {
        this.seaLevel = seaLevel;
        this.treeLine = treeLine;
        this.snowLine = snowLine;
        this.seaType = seaType;
    }

    /**
     * Types written by the generator's base pass rather than by a feature, so the rules may replace them.
     * OCEAN only means "below sea level when generated", so a tile raised above sea level (e.g. by a mountain) loses it.
     */
    private static boolean isUnclaimed(TileType type) {
        return type == null || type == TileType.GRASS || type == TileType.OCEAN;
    }

    /** At or below sea level, matching the generator, which only makes land above sea level. */
    public boolean isUnderwater(Tile tile) {
        return tile.getElevation() <= seaLevel;
    }

    public boolean isAboveTreeLine(Tile tile) {
        return tile.getElevation() >= treeLine;
    }

    /** A tile has trees if a feature (e.g. a forest) has marked it as FOREST. */
    public boolean hasTrees(Tile tile) {
        return tile.getType() == TileType.FOREST;
    }

    /** Trees may only grow on dry land between the sand and the tree line. */
    public boolean allowsTrees(Tile tile) {
        double elevation = tile.getElevation();
        return !isUnderwater(tile) && elevation >= seaLevel + SAND_HEIGHT && elevation < treeLine;
    }

    /**
     * The final type of a tile. The existing type is kept unless forbidden by a rule.
     * Priority order (from highest to lowest):
     * 1. At or below sea level is always the sea type (OCEAN or WATER), whatever a feature set there.
     * 2. Feature water (rivers, lakes) above sea level stays WATER.
     * 3. At or above the snow line is SNOW; at or above the tree line is STONE (removes trees there).
     * 4. Trees outside the tree band (i.e. on the beach) fall back to the elevation band.
     * 5. Any other feature type (FOREST, SAND, SWAMP, ...) is kept.
     * 6. Otherwise (GRASS, OCEAN raised above sea level, or no type), the elevation band (SAND near the shore,
     *    else GRASS).
     * Subject to change
     */
    public TileType classify(Tile tile) {
        double elevation = tile.getElevation();
        TileType existingType = tile.getType();

        if (isUnderwater(tile)) {
            return seaType;
        }
        if (existingType == TileType.WATER) {
            return TileType.WATER;
        }
        if (elevation >= snowLine) {
            return TileType.SNOW;
        }
        if (elevation >= treeLine) {
            return TileType.STONE;
        }
        if (hasTrees(tile) && !allowsTrees(tile)) {
            return lowlandBand(elevation);
        }
        if (!isUnclaimed(existingType)) {
            return existingType;
        }
        return lowlandBand(elevation);
    }

    /** Default type (if no existing type or grass that's subject to change due to sand) */
    private TileType lowlandBand(double elevation) {
        if (elevation < seaLevel + SAND_HEIGHT) {
            return TileType.SAND;
        }
        return TileType.GRASS;
    }
}
