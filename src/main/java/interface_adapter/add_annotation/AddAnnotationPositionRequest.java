package interface_adapter.add_annotation;

/**
 * The purpose of this class is to act as a container to bring AnnotationPosition
 * data from the view layer to the controller layer without breaking DIP.
 */
public final class AddAnnotationPositionRequest {
    // These values are null when unset.
    private final Double x;
    private final Double y;
    private final Double width;
    private final Double height;

    /**
     * Creates an AnnotationPositionRequest with the given position and size.
     * 
     * Using Double wrapper allows nullability
     * 
     * @param inputX the x-coordinate, or null if unset
     * @param inputY the y-coordinate, or null if unset
     * @param inputWidth the width, or null if unset
     * @param inputHeight the height, or null if unset
     */
    public AddAnnotationPositionRequest(
        final Double inputX, 
        final Double inputY, 
        final Double inputWidth, 
        final Double inputHeight) {
        this.x = inputX;
        this.y = inputY;
        this.width = inputWidth;
        this.height = inputHeight;
    }

    /** Returns the x-coordinate of the annotation position. */
    public double getX() {
        return x;
    }

    /** Returns the y-coordinate of the annotation position. */
    public double getY() {
        return y;
    }

    /** Returns the width of the annotation position. */
    public double getWidth() {
        return width;
    }
    
    /** Returns the height of the annotation position. */
    public double getHeight() {
        return height;
    }
}