package interface_adapter.welcomeMenu;

import interface_adapter.ViewManagerModel;
import interface_adapter.game.GameViewModel;
import interface_adapter.game.GameState;
import use_case.start_round.StartRoundInputBoundary;
import use_case.welcomeMenu.WelcomeInputData;
import use_case.welcomeMenu.WelcomeOutputBoundary;
import use_case.welcomeMenu.WelcomeOutputData;

public class WelcomePresenter implements WelcomeOutputBoundary {
    private final WelcomeOutputBoundary welcomePresenter;
    private final StartRoundInputBoundary startRoundInteractor;
    //private final WelcomeViewModel welcomeViewModel;
    //private final GameViewModel gameViewModel;
    //private final ViewManagerModel viewManagerModel;

    public WelcomePresenter(//ViewManagerModel viewManagerModel,
                          //GameViewModel gameViewModel,
                          //WelcomeViewModel welcomeViewModel
                            WelcomeOutputBoundary welcomePresenter,
                            StartRoundInputBoundary startRoundInteractor) {
        //this.viewManagerModel = viewManagerModel;
        //this.gameViewModel = gameViewModel;
        //this.welcomeViewModel = welcomeViewModel;
        this.welcomePresenter = welcomePresenter;
        this.startRoundInteractor = startRoundInteractor;
    }


    @Override
    public void startGame(WelcomeInputData welcomeInputData) {
        final String username = welcomeInputData.getUsername();

        if (username == null || username.isBlank()) {
            welcomePresenter.prepareFailView("No player found. Please enter a username first.");
        }
        else {
            // Start the round first so the game view is already populated when it appears.
            startRoundInteractor.execute();
            welcomePresenter.prepareSuccessView(new WelcomeOutputData(username));
        }
    }

    @Override
    public void switchToStatsView() {
        welcomePresenter.switchToStatsView();
    }
}

