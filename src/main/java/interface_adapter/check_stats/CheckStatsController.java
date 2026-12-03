package interface_adapter.check_stats;

import use_case.check_stats.CheckStatsInputBoundary;
import use_case.check_stats.CheckStatsInputData;

/**
 * Controller for the Check Stats use case
 */
public class CheckStatsController {
    private final CheckStatsInputBoundary checkStatsUseCaseInteractor;

    public CheckStatsController(CheckStatsInputBoundary checkStatsUseCaseInteractor) {
        this.checkStatsUseCaseInteractor = checkStatsUseCaseInteractor;
    }

    /**
     * Executes the Check Stats use case
     * @param username the username of the current player
     */
    public void execute(String username) {
        final CheckStatsInputData checkStatsInputData = new CheckStatsInputData(username);
        checkStatsUseCaseInteractor.execute(checkStatsInputData);
    }

    public void switchToWelcomeView() {
        checkStatsUseCaseInteractor.switchToWelcomeView();
    }
}
