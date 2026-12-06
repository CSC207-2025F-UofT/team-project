package use_case.move_shape;

/**
 * The Output Boundary for the Move Shape Use Case.
 */
public interface MoveShapeOutputBoundary {

    /**
     * Prepares the success view for the Move Shape Use Case.
     * @param outputData the output data
     */
    void prepareSuccessView(MoveShapeOutputData outputData);

    /**
     * Prepares the failure view for the Move Shape Use Case.
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
