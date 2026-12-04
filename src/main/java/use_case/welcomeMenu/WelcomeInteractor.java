package use_case.welcomeMenu;

import use_case.start_round.StartRoundInputBoundary;

/**
 * interactor for the welcome use case
 */
public class WelcomeInteractor implements use_case.welcomeMenu.WelcomeInputBoundary {
    private final WelcomeOutputBoundary welcomePresenter;
    private final StartRoundInputBoundary startRoundInteractor;

    public WelcomeInteractor(
                           WelcomeOutputBoundary welcomeOutputBoundary,
                             StartRoundInputBoundary startRoundInteractor) {
        this.welcomePresenter = welcomeOutputBoundary;
        this.startRoundInteractor = startRoundInteractor;
    }

    @Override
    public void startGame() {
        // Start the round first so the game view is already populated when it appears.
        startRoundInteractor.execute();
        welcomePresenter.prepareSuccessView();
    }

}
