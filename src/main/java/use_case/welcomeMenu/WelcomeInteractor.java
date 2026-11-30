package use_case.welcomeMenu;

public class WelcomeInteractor implements WelcomeInputBoundary {
    //private final WelcomeDataAccessInterface welcomeDataAccessObject;
    private final WelcomeOutputBoundary welcomePresenter;

    public WelcomeInteractor(//WelcomeDataAccessInterface welcomeDataAccessInterface,
                           WelcomeOutputBoundary welcomeOutputBoundary) {
        //this.userDataAccessObject = userDataAccessInterface;
        this.welcomePresenter = welcomeOutputBoundary;
    }

    @Override
    public void execute(WelcomeInputData welcomeInputData) {
        startRoundInteractor.execute();
    }
}
