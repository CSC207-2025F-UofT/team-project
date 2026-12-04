package com.terrain.interface_adapter;


// utility class for mapping tile types and elevations to colors
public final class ColorPalette {

    private ColorPalette() {
    }

    // returns the color of the named tile type at a given elevation, normalized for elevation range
    public static Rgb colorAt(String tileType, double elevation, double minElevation, double maxElevation) {
        double t = maxElevation == minElevation ? 0.0 : (elevation - minElevation) / (maxElevation - minElevation);
        return colorAtPercent(tileType, Math.clamp(t, 0.0, 1.0));
    }

    private static Rgb colorAtPercent(String tileType, double t) {
        return switch (tileType) {
            case "GRASS" -> new Rgb(0.1, 0.3 + 0.5 * t, 0.1);
            case "WATER" -> new Rgb(0.0, 0.2 + 0.3 * t, 0.4 + 0.4 * t);
            case "STONE" -> new Rgb(0.3 + 0.4 * t, 0.3 + 0.4 * t, 0.3 + 0.4 * t);
            case "SAND" -> new Rgb(0.8 + 0.2 * t, 0.7 + 0.2 * t, 0.5 + 0.2 * t);
            case "SNOW" -> new Rgb(1.0, 1.0, 1.0);
            case "FOREST" -> new Rgb(0.0, 0.2 + 0.5 * t, 0.0);
            case "SWAMP" -> new Rgb(0.0, 0.3 + 0.4 * t, 0.0);
            default -> throw new IllegalArgumentException("Unknown tile type: " + tileType);
        };
    }

    // simple data class to hold RGB values
    public record Rgb(double red, double green, double blue) {
        public Rgb {
            if (red < 0.0 || red > 1.0 || green < 0.0 || green > 1.0 || blue < 0.0 || blue > 1.0) {
                throw new IllegalArgumentException("RGB values must be in the range [0.0, 1.0]");
            }
        }
    }
}
