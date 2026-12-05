package interface_adapter.welcome;

import use_case.welcome.WelcomeInputBoundary;

/** Called by the welcome screen (and other screens' Home/Back buttons). Only passes requests on. */
public class WelcomeController {
    private final WelcomeInputBoundary welcomeInteractor;

    public WelcomeController(WelcomeInputBoundary welcomeInteractor) {
        this.welcomeInteractor = welcomeInteractor;
    }

    public void switchTo(String viewName) {
        welcomeInteractor.switchTo(viewName);
    }

    public void loadHome() {
        welcomeInteractor.loadHome();
    }
}