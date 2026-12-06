package entity;

public class Shape extends Layer {
    private final ShapeType type;
    private final String colour;
    private final double width;
    private final double size;

    public Shape(String name, ShapeType type, String colour, double width, double size) {
        super(name);
        if (type == null) {
            throw new IllegalArgumentException("Shape type cannot be null");
        }
        if (colour == null || !colour.matches("#[0-9A-Fa-f]{6}")) {
            throw new IllegalArgumentException("Colour must be a hex string like #FF0000");
        }
        if (width <= 0) {
            throw new IllegalArgumentException("Width must be positive");
        }
        if (size <= 0) {
            throw new IllegalArgumentException("Size must be positive");
        }
        this.type = type;
        this.colour = colour.toUpperCase();
        this.width = width;
        this.size = size;
    }

    /** Restores a saved shape without replacing its layer ID. */
    public Shape(String layerId, String name, int x, int y, ShapeType type,
                 String colour, double width, double size) {
        super(layerId, name, x, y);
        if (type == null || colour == null || !colour.matches("#[0-9A-Fa-f]{6}")
                || !Double.isFinite(width) || width <= 0
                || !Double.isFinite(size) || size <= 0) {
            throw new IllegalArgumentException("Invalid saved shape.");
        }
        this.type = type;
        this.colour = colour.toUpperCase();
        this.width = width;
        this.size = size;
    }

    public ShapeType getType() {
        return type;
    }

    public String getColour() {
        return colour;
    }

    public double getWidth() {
        return width;
    }

    public double getSize() {
        return size;
    }

    // Moves the shape so its centre is at (centreX, centreY).
    public void centreAt(double centreX, double centreY) {
        setPosition((int) Math.round(centreX - size / 2), (int) Math.round(centreY - size / 2));
    }
}
