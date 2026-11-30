package use_case.welcomeMenu;

import use_case.start_round.StartRoundInputBoundary;

public class WelcomeInteractor implements use_case.welcomeMenu.WelcomeInputBoundary {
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
        // Start the round first so the game view is already populated when it appears.
        startRoundInteractor.execute();
        welcomePresenter.prepareSuccessView();
    }

//    @Override
//    public void switchToStatsView() {
//        welcomePresenter.switchToStatsView();
//    }
}
