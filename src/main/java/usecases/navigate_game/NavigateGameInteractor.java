package usecases.navigate_game;

import entities.ChessGame;
import usecases.evaluate_position.EvaluatePositionInputBoundary;
// TODO: Requires the IActiveGameStorage and IUserStorage interfaces.
import usecases.storage_interfaces.IActiveGameStorage;
import usecases.storage_interfaces.IUserStorage;

import java.util.ArrayList;

public class NavigateGameInteractor implements NavigateGameInputBoundary {
    private final NavigateGameOutputBoundary presenter;
    private final IActiveGameStorage activeGameStorage;
    private final IUserStorage userStorage;
    private final EvaluatePositionInputBoundary evaluatePositionInteractor;

    /**
     * Creates the use case with its output, evaluation and storage dependencies.
     *
     * @param evaluatePositionInteractor input boundary for evaluating selected positions
     * @param presenter output boundary for navigation results
     * @param activeGameStorage storage for the active game and its current position index
     * @param userStorage storage for the selected username
     */
    public NavigateGameInteractor(EvaluatePositionInputBoundary evaluatePositionInteractor,
                                  NavigateGameOutputBoundary presenter,
                                  IActiveGameStorage activeGameStorage,
                                  IUserStorage userStorage) {
        this.activeGameStorage = activeGameStorage;
        this.presenter = presenter;
        this.userStorage = userStorage;
        this.evaluatePositionInteractor = evaluatePositionInteractor;
    }

    /**
     * Attempts to select the position immediately after the stored position.
     */
    @Override
    public void nextMove() {
        int currentMove = this.activeGameStorage.getCurrentMove();
        setMove(currentMove + 1);
    }

    /**
     * Attempts to select the position immediately before the stored position.
     */
    @Override
    public void prevMove() {
        int currentMove = this.activeGameStorage.getCurrentMove();
        setMove(currentMove - 1);
    }

    /**
     * Selects and publishes a position, then requests its evaluation.
     * The active game, its position list and the selected username must be available.
     * An out-of-range index publishes a failure and leaves the stored index unchanged.
     *
     * @param moveNum zero-based index in the active game's list of positions
     */
    @Override
    public void setMove(int moveNum) {
        ChessGame game = this.activeGameStorage.getActiveGame();
        ArrayList<String> moveList = game.getBoardStateList();
        int gameLength = moveList.size();
        if (moveNum >= gameLength || moveNum < 0) {
            presenter.setBoardState(new NavigateGameOutputData("", false, false, false));
        } else {
            String fenMove = moveList.get(moveNum);
            activeGameStorage.setCurrentMove(moveNum);
            String username = userStorage.getUsername();
            boolean isWhite = username.equalsIgnoreCase(game.getWhiteUser());
            boolean isBlack = username.equalsIgnoreCase(game.getBlackUser());

            presenter.setBoardState(new NavigateGameOutputData(fenMove, isWhite, isBlack, true));
            evaluatePositionInteractor.execute(fenMove);
        }
    }
}
