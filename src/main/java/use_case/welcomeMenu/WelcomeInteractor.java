package use_case.welcomeMenu;

import use_case.start_round.StartRoundInputBoundary;

public class WelcomeInteractor implements WelcomeInputBoundary {
    //private final WelcomeDataAccessInterface welcomeDataAccessObject;
    private final WelcomeOutputBoundary welcomePresenter;
    private final StartRoundInputBoundary startRoundInteractor;

    public WelcomeInteractor(//WelcomeDataAccessInterface welcomeDataAccessInterface,
                           WelcomeOutputBoundary welcomeOutputBoundary,
                             StartRoundInputBoundary startRoundInteractor) {
        //this.userDataAccessObject = userDataAccessInterface;
        this.welcomePresenter = welcomeOutputBoundary;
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
