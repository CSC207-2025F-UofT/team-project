package interface_adapter.game_flow;

import entity.Round;
import interface_adapter.ViewManagerModel;
import interface_adapter.check_stats.CheckStatsController;
import interface_adapter.finish_round.FinishRoundController;
import interface_adapter.welcomeMenu.WelcomeController;
import interface_adapter.welcomeMenu.WelcomeViewModel;

/**
 * Decides what happens next in the game. This is the only class that knows
 * which use case or screen follows which.
 */
public class GameFlowMediator implements GameMediator {
    private final ViewManagerModel viewManagerModel;
    private final WelcomeViewModel welcomeViewModel;
    private final WelcomeController welcomeController;
    private final FinishRoundController finishRoundController;
    private final CheckStatsController checkStatsController;

    /** The screen the stats were opened from, so closing them can go back to it. */
    private String screenBeforeStats = WelcomeViewModel.VIEW_NAME;

    public GameFlowMediator(ViewManagerModel viewManagerModel,
                            WelcomeViewModel welcomeViewModel,
                            WelcomeController welcomeController,
                            FinishRoundController finishRoundController,
                            CheckStatsController checkStatsController) {
        this.viewManagerModel = viewManagerModel;
        this.welcomeViewModel = welcomeViewModel;
        this.welcomeController = welcomeController;
        this.finishRoundController = finishRoundController;
        this.checkStatsController = checkStatsController;
    }

    @Override
    public void playRequested() {
        // Starts a round, then shows the game screen.
        welcomeController.startGame();
    }

    @Override
    public void roundFinished(Round round, String correctCity) {
        finishRoundController.execute(currentUsername(), round, correctCity);
    }

    @Override
    public void statsRequested() {
        screenBeforeStats = viewManagerModel.getCurrentViewName();
        checkStatsController.execute(currentUsername());
    }

    @Override
    public void statsClosed() {
        showScreen(screenBeforeStats);
    }

    @Override
    public void menuRequested() {
        showScreen(WelcomeViewModel.VIEW_NAME);
    }

    private String currentUsername() {
        return welcomeViewModel.getState().getUsername();
    }

    private void showScreen(String viewName) {
        viewManagerModel.setState(viewName);
        viewManagerModel.notifyViewChanged();
    }
}
