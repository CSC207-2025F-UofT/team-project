package interface_adapter.check_stats;

import use_case.check_stats.CheckStatsOutputBoundary;
import interface_adapter.ViewManagerModel;
import interface_adapter.welcomeMenu.WelcomeViewModel;
import use_case.check_stats.CheckStatsOutputData;

/**
 * Presenter for the CheckStats use case.
 */
public class CheckStatsPresenter implements CheckStatsOutputBoundary {
    private final ViewManagerModel viewManagerModel;
    private final CheckStatsViewModel checkStatsViewModel;

    public CheckStatsPresenter(ViewManagerModel viewManagerModel,
                               CheckStatsViewModel checkStatsViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.checkStatsViewModel = checkStatsViewModel;
    }

    @Override
    public void prepareSuccessView(CheckStatsOutputData outputData) {
        final CheckStatsState state = checkStatsViewModel.getState();
        state.setTitle(outputData.getUsername() + "'s stats");
        state.setPoints("Total points: " + outputData.getPoints());
        state.setGamesPlayed("Games played: " + outputData.getGamesPlayed());
        state.setWinPercentage("Win %: " + outputData.getWinPercentage());
        state.setCurrentStreak("Current streak: " + outputData.getCurrentStreak());
        state.setLongestStreak("Longest streak: " + outputData.getLongestStreak());

        state.setGuessDistribution(outputData.getGuessDistribution().clone());
        state.setError(null);

        checkStatsViewModel.setState(state);
        checkStatsViewModel.notifyStateChanged();

        viewManagerModel.setState(CheckStatsViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final CheckStatsState state = checkStatsViewModel.getState();
        state.setError(errorMessage);
        checkStatsViewModel.notifyStateChanged();
    }

    @Override
    public void switchToWelcomeView() {
        viewManagerModel.setState(WelcomeViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
