package use_case.draw_shape;

/**
 * Input Boundary for the Draw Shape Use Case.
 */
public interface DrawShapeInputBoundary {

    /**
     * Executes the Draw Shape Use Case.
     * @param drawShapeInputData the input data for this use case
     */
    void execute(DrawShapeInputData drawShapeInputData);
}
