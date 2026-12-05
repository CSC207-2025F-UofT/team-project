package use_case.move_stroke;

/**
 * Input Boundary for the Move Stroke Use Case.
 */
public interface MoveStrokeInputBoundary {

    /**
     * Executes the Move Stroke Use Case.
     * @param moveStrokeInputData the input data for this use case
     */
    void execute(MoveStrokeInputData moveStrokeInputData);
}
