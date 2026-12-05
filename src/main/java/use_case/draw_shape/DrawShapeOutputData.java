package use_case.draw_shape;

import java.util.List;

/**
 * Output Data for the Draw Shape Use Case.
 */
public class DrawShapeOutputData {

    private final String layerId;
    private final String shapeType;
    private final String colour;
    private final double width;
    private final double size;
    private final double x;
    private final double y;
    private final boolean visible;
    private final List<String> layerNames;

    public DrawShapeOutputData(String layerId, String shapeType, String colour, double width,
                               double size, double x, double y, boolean visible, List<String> layerNames) {
        this.layerId = layerId;
        this.shapeType = shapeType;
        this.colour = colour;
        this.width = width;
        this.size = size;
        this.x = x;
        this.y = y;
        this.visible = visible;
        this.layerNames = layerNames;
    }

    public String getLayerId() {
        return layerId;
    }

    public String getShapeType() {
        return shapeType;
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

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public boolean isVisible() {
        return visible;
    }

    public List<String> getLayerNames() {
        return layerNames;
    }
}
