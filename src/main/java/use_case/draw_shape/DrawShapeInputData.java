package use_case.draw_shape;

/**
 * The Input Data for the Draw Shape Use Case.
 */
public class DrawShapeInputData {

    private final String shapeType;
    private final String colour;
    private final String width;
    private final double centreX;
    private final double centreY;
    private final double size;

    /**
     * @param shapeType the chosen shape: "CIRCLE", "SQUARE", "STAR", "HEART"
     * @param colour the colour as a hex code
     * @param width the outline width of shape
     * @param centreX the x position of the shape's centre
     * @param centreY the y position of the shape's centre
     * @param size the width and height of the shape, from how far the user dragged
     */
    public DrawShapeInputData(String shapeType, String colour, String width, double centreX, double centreY,
                              double size) {
        this.shapeType = shapeType;
        this.colour = colour;
        this.width = width;
        this.centreX = centreX;
        this.centreY = centreY;
        this.size = size;
    }

    String getShapeType() {
        return shapeType;
    }

    String getColour() {
        return colour;
    }

    String getWidth() {
        return width;
    }

    double getCentreX() {
        return centreX;
    }

    double getCentreY() {
        return centreY;
    }

    double getSize() {
        return size;
    }
}
