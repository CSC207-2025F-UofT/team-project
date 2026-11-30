package interface_adapter.welcome;

import interface_adapter.ViewManagerModel;

/** Called by the welcome screen's buttons.*/
public class WelcomeController {
    private final ViewManagerModel viewManagerModel;

    /**
     * Connects the controller to the screen switcher.
     *
     * @param viewManagerModel switches screens
     */
    public WelcomeController(ViewManagerModel viewManagerModel) {
        this.viewManagerModel = viewManagerModel;
    }

    /**
     * Shows another screen.
     *
     * @param viewName one of ViewNames, e.g. ViewNames.ADD_CLOTHING
     */
    public void switchTo(String viewName) {
        viewManagerModel.setState(viewName);
        viewManagerModel.firePropertyChanged();
    }
}
