package interface_adapters.game_eval;

import usecases.evaluate_position.EvaluatePositionInputBoundary;

/** Controller for the Evaluate Position use case. */
public class EvaluatePositionController {
    private final EvaluatePositionInputBoundary evaluateInteractor;

    /**
     * Creates the controller.
     *
     * @param evaluateInteractor the Evaluate Position use case to call
     */
    public EvaluatePositionController(EvaluatePositionInputBoundary evaluateInteractor) {
        this.evaluateInteractor = evaluateInteractor;
    }

    /** Evaluates the position currently shown on the board. */
    public void evaluate() {
        evaluateInteractor.execute();
    }
}
