package interface_adapter.game_running;

import interface_adapter.ViewManagerModel;
import interface_adapter.game_summary.GameSummaryState;
import interface_adapter.game_summary.GameSummaryViewModel;
import use_case.log_input.LogInputOutputBoundary;
import use_case.log_input.LogInputOutputData;

/**
 * The Presenter for the Log Input Use Case.
 * Nothing on the game running screen changes. Each logged guess is added as a row to the
 * Game Summary state, so the summary is already filled in by the time it's shown.
 */
public class LogInputPresenter implements LogInputOutputBoundary {
    private final GameSummaryViewModel gameSummaryViewModel;
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates the Log Input Presenter.
     * @param gameSummaryViewModel the view model for the game summary screen
     * @param viewManagerModel the model that controls which screen is shown
     */
    public LogInputPresenter(GameSummaryViewModel gameSummaryViewModel, ViewManagerModel viewManagerModel) {
        this.gameSummaryViewModel = gameSummaryViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    /**
     * Adds the logged guess as a row to the Game Summary state and updates the question count.
     * @param outputData the logged guess, along with its round number
     */
    @Override
    public void prepareSuccessView(LogInputOutputData outputData) {
        final GameSummaryState state = gameSummaryViewModel.getState();

        // Same order the GameSummaryView reads them in: {round, question, team, guess, correct, points}
        final String[] row = {
                String.valueOf(outputData.getRoundNumber()),
                outputData.getQuestionText(),
                outputData.getTeam(),
                outputData.getGuess(),
                String.valueOf(outputData.isCorrect()),
                String.valueOf(outputData.getPointsAwarded())
        };

        state.addRow(row);
        state.setQuestionCount(outputData.getRoundNumber());
        state.setTeamWon(outputData.getWinningTeam());
        state.setTeamLost(outputData.getLosingTeam());
        gameSummaryViewModel.notifyStateChanged();
    }

    /**
     * Prints the failure to the console, since logging doesn't show anything on screen.
     * @param errorMessage the explanation of the failure
     */
    @Override
    public void prepareFailView(String errorMessage) {
        System.out.println("Log failed: " + errorMessage);
    }
}
