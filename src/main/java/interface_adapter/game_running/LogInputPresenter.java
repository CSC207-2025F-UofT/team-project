package interface_adapter.game_running;

import interface_adapter.ViewManagerModel;
import interface_adapter.game_summary.GameSummaryState;
import interface_adapter.game_summary.GameSummaryViewModel;
import use_case.log_input.LogInputOutputBoundary;
import use_case.log_input.LogInputOutputData;

/**
 * The Presenter for the Log Input Use Case.
 * Logging is entirely back end, so nothing in the view changes.
 */
public class LogInputPresenter implements LogInputOutputBoundary {
    private final GameSummaryViewModel gameSummaryViewModel;
    private final ViewManagerModel viewManagerModel;

    public LogInputPresenter(GameSummaryViewModel gameSummaryViewModel, ViewManagerModel viewManagerModel) {
        this.gameSummaryViewModel = gameSummaryViewModel;
        this.viewManagerModel = viewManagerModel;
    }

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

    @Override
    public void prepareFailView(String errorMessage) {
        System.out.println("Log failed: " + errorMessage);
    }
}
