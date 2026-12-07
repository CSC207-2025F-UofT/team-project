package usecases.navigate_game;

public interface NavigateGameOutputBoundary {
    /**
     * Receives the result of a navigation request.
     *
     * @param outputData selected position and player colors, or a failure result
     */
    void setBoardState(NavigateGameOutputData outputData);
}
