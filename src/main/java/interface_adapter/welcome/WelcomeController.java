package interface_adapter.welcome;

import interface_adapter.ViewManagerModel;
import use_case.welcome.WelcomeInputBoundary;

/** Called by the welcome screen: switches screens and loads name + weather. */
public class WelcomeController {
    private final ViewManagerModel viewManagerModel;
    private WelcomeInputBoundary welcomeInteractor;   // NOT final: the 1-arg constructor leaves it empty

    /** Used by the closet screen's Back button (only switches screens). */
    public WelcomeController(ViewManagerModel viewManagerModel) {
        this.viewManagerModel = viewManagerModel;
    }

    /** Used by the welcome screen (switches screens + loads name and weather). */
    public WelcomeController(ViewManagerModel viewManagerModel, WelcomeInputBoundary welcomeInteractor) {
        this.viewManagerModel = viewManagerModel;
        this.welcomeInteractor = welcomeInteractor;
    }

    public void switchTo(String viewName) {
        viewManagerModel.setState(viewName);
        viewManagerModel.firePropertyChanged();
    }

    public void loadHome() {
        if (welcomeInteractor != null) {
            welcomeInteractor.loadHome();
        }
    }
}