package interface_adapters.board.navigate_game;

import usecases.navigate_game.NavigateGameInputBoundary;

public class NavigateController {
    private NavigateGameInputBoundary navigateGameInteractor;

    /**
     * Creates a controller that delegates navigation requests.
     *
     * @param navigateGameInteractor input boundary for navigation
     */
    public NavigateController(NavigateGameInputBoundary navigateGameInteractor){
        this.navigateGameInteractor = navigateGameInteractor;
    }

    /**
     * Requests the position after the current position.
     */
    public void nextMove(){
        navigateGameInteractor.nextMove();
    }

    /**
     * Requests the position before the current position.
     */
    public void prevMove(){
        navigateGameInteractor.prevMove();
    }

    /**
     * Requests the specified position in the active game.
     *
     * @param moveNum zero-based index of the requested position
     */
    public void setMove(int moveNum){
        navigateGameInteractor.setMove(moveNum);
    }
}
