package interface_adapter.welcomeMenu;

import interface_adapter.ViewManagerModel;
import interface_adapter.game.GameViewModel;
import use_case.welcomeMenu.WelcomeOutputBoundary;

/**
 * Presenter for the welcome use case
 */
public class WelcomePresenter implements WelcomeOutputBoundary {
    //private final WelcomeOutputBoundary welcomePresenter;
    //private final StartRoundInputBoundary startRoundInteractor;
    private final ViewManagerModel viewManagerModel;

    public WelcomePresenter(ViewManagerModel viewManagerModel
                            //WelcomeOutputBoundary welcomePresenter
                            //StartRoundInputBoundary startRoundInteractor
                            ) {
        this.viewManagerModel = viewManagerModel;
        //this.welcomePresenter = welcomePresenter;
        //this.startRoundInteractor = startRoundInteractor;
    }

    @Override
    public void prepareSuccessView() {
        viewManagerModel.setState(GameViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

//    @Override
//    public void switchToStatsView() {
//        welcomePresenter.switchToStatsView();
//    }
}

