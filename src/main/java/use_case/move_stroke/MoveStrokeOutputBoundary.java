package use_case.move_stroke;

/**
 * The Output Boundary for the Move Stroke Use Case.
 */
public interface MoveStrokeOutputBoundary {

    /**
     * Prepares the success view for the Move Stroke Use Case.
     * @param outputData the output data
     */
    void prepareSuccessView(MoveStrokeOutputData outputData);

    /**
     * Prepares the failure view for the Move Stroke Use Case.
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
