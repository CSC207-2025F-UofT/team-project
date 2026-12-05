package interface_adapter.draw_shape;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The state for the Draw Shape View Model
 */
public class DrawShapeState {
    private String selectedShapeType = "CIRCLE"; // initial shape
    private String currentColour = "#000000"; // initial colour
    private String currentWidth = "3"; // initial width

    private final List<DrawnShape> drawnShapes = new ArrayList<>();
    private List<String> layerNames = new ArrayList<>();

    private String error;

    public String getSelectedShapeType() {
        return selectedShapeType;
    }

    public void setSelectedShapeType(String selectedShapeType) {
        this.selectedShapeType = selectedShapeType;
    }

    public String getCurrentColour() {
        return currentColour;
    }

    public void setCurrentColour(String currentColour) {
        this.currentColour = currentColour;
    }

    public String getCurrentWidth() {
        return currentWidth;
    }

    public void setCurrentWidth(String currentWidth) {
        this.currentWidth = currentWidth;
    }

    public void clearDrawnShapes() { drawnShapes.clear(); }

    public List<DrawnShape> getDrawnShapes() {
        return Collections.unmodifiableList(drawnShapes);
    }

    public void addDrawnShape(String layerId, String shapeType, String colour, double width,
                              double size, double x, double y) {
        drawnShapes.removeIf(shape -> shape.getLayerId().equals(layerId));
        drawnShapes.add(new DrawnShape(layerId, shapeType, colour, width, size, x, y));
    }

    public void moveDrawnShape(String layerId, double x, double y) {
        for (DrawnShape shape : drawnShapes) {
            if (shape.getLayerId().equals(layerId)) {
                shape.x = x;
                shape.y = y;
            }
        }
    }

    public List<String> getLayerNames() {
        return Collections.unmodifiableList(layerNames);
    }

    public void setLayerNames(List<String> layerNames) {
        this.layerNames = new ArrayList<>(layerNames);
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public static class DrawnShape {
        private final String layerId;
        private final String shapeType;
        private final String colour;
        private final double width;
        private final double size;
        private double x;
        private double y;

        public DrawnShape(String layerId, String shapeType, String colour, double width,
                          double size, double x, double y) {
            this.layerId = layerId;
            this.shapeType = shapeType;
            this.colour = colour;
            this.width = width;
            this.size = size;
            this.x = x;
            this.y = y;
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

        public boolean contains(double px, double py) {
            return px >= x && px <= x + size && py >= y && py <= y + size;
        }
    }
}
