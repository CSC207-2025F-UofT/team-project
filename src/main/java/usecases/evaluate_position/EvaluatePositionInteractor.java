package usecases.evaluate_position;

import entities.ChessGame;
import entities.ComputerEval;
import usecases.api_interfaces.IComputerEvaluation;
import usecases.storage_interfaces.IActiveGameStorage;

/**
 * Interactor for the Evaluate Position use case.
 * Asks the chess engine to evaluate the position currently shown on the board.
 */
public class EvaluatePositionInteractor implements EvaluatePositionInputBoundary {
    private static final int DEPTH = 12;

    private final EvaluatePositionOutputBoundary presenter;
    private final IComputerEvaluation computer;
    private final IActiveGameStorage activeGameStorage;

    /**
     * Creates the interactor.
     *
     * @param presenter         where the evaluation is sent
     * @param computer          the chess engine
     * @param activeGameStorage where the open game and current move are stored
     */
    public EvaluatePositionInteractor(EvaluatePositionOutputBoundary presenter,
                                      IComputerEvaluation computer,
                                      IActiveGameStorage activeGameStorage) {
        this.presenter = presenter;
        this.computer = computer;
        this.activeGameStorage = activeGameStorage;
    }

    /**
     * Evaluates the position at the current move of the open game.
     * Reports a failure if there is no position or the engine can't be reached.
     */
    @Override
    public void execute() {
        try {
            ChessGame game = activeGameStorage.getActiveGame();
            String fen = game.getBoardStateList().get(activeGameStorage.getCurrentMove());
            ComputerEval eval = computer.getEvaluation(fen, DEPTH);
            presenter.setEvaluation(new EvaluatePositionOutputData(eval.getEvaluation(), true));
        } catch (Exception e) {
            presenter.setEvaluation(new EvaluatePositionOutputData(0, false));
        }
    }
}
