package use_case.welcome_menu;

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
    public void startGame() {
        startRoundInteractor.execute();
        welcomePresenter.prepareSuccessView();

            // Start the round first so the game view is already populated when it appears.
            startRoundInteractor.execute();
            welcomePresenter.prepareSuccessView(new WelcomeOutputData());
    }

    @Override
    public void switchToStatsView() {
        welcomePresenter.switchToStatsView();
    }
}
