package interface_adapter.draw_shape;

import use_case.draw_shape.DrawShapeInputBoundary;
import use_case.draw_shape.DrawShapeInputData;

/**
 * Controller for the Draw Shape Use Case.
 */
public class DrawShapeController {
    private final DrawShapeInputBoundary drawShapeUseCaseInteractor;

    public DrawShapeController(DrawShapeInputBoundary drawShapeUseCaseInteractor) {
        this.drawShapeUseCaseInteractor = drawShapeUseCaseInteractor;
    }

    /**
     * Executes the Draw Shape Use Case.
     * @param shapeType the chosen shape
     * @param colour the colour as a hex code
     * @param width the outline width
     * @param centreX the x position of the shape's centre
     * @param centreY the y position of the shape's centre
     * @param size the width and height of the shape
     */
    public void execute(String shapeType, String colour, String width, double centreX, double centreY,
                        double size) {
        final DrawShapeInputData drawShapeInputData =
                new DrawShapeInputData(shapeType, colour, width, centreX, centreY, size);

        drawShapeUseCaseInteractor.execute(drawShapeInputData);
    }
}
