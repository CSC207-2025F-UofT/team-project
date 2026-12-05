package use_case.draw_shape;

/**
 * The Output Boundary for the Draw Shape Use Case.
 */
public interface DrawShapeOutputBoundary {

    /**
     * Prepares the success view for the Draw Shape Use Case.
     * @param outputData the output data
     */
    void prepareSuccessView(DrawShapeOutputData outputData);

    /**
     * Prepares the failure view for the Draw Shape Use Case.
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
