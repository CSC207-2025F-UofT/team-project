package interface_adapter.welcomeMenu;

import interface_adapter.ViewManagerModel;
import interface_adapter.game.GameViewModel;
import use_case.welcomeMenu.WelcomeOutputBoundary;

/**
 * Presenter for the welcome use case
 */
public class WelcomePresenter implements WelcomeOutputBoundary {
    private final ViewManagerModel viewManagerModel;

    public WelcomePresenter(ViewManagerModel viewManagerModel
                            ) {
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView() {
        viewManagerModel.setState(GameViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}

