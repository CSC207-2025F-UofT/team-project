package use_case.move_shape;

/**
 * Input Boundary for the Move Shape Use Case.
 */
public interface MoveShapeInputBoundary {

    /**
     * Executes the Move Shape Use Case.
     * @param moveShapeInputData the input data for this use case
     */
    void execute(MoveShapeInputData moveShapeInputData);
}
