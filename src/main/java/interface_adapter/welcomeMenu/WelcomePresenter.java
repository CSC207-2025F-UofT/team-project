package interface_adapter.welcomeMenu;

import interface_adapter.ViewManagerModel;
import interface_adapter.game.GameViewModel;
import use_case.start_round.StartRoundInputBoundary;
import use_case.welcomeMenu.WelcomeOutputBoundary;
import use_case.welcomeMenu.WelcomeOutputData;

public class WelcomePresenter implements WelcomeOutputBoundary {
    //private final WelcomeOutputBoundary welcomePresenter;
    //private final StartRoundInputBoundary startRoundInteractor;
    private final ViewManagerModel viewManagerModel;

    public WelcomePresenter(ViewManagerModel viewManagerModel
                            //WelcomeOutputBoundary welcomePresenter,
                            //StartRoundInputBoundary startRoundInteractor
                            ) {
        this.viewManagerModel = viewManagerModel;
        //this.welcomePresenter = welcomePresenter;
        //this.startRoundInteractor = startRoundInteractor;
    }

    @Override
    public void prepareSuccessView() {
        // Requires VIEW_NAME to be uncommented in GameViewModel.
        viewManagerModel.setState(GameViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

//    @Override
//    public void startGame() {
//
//            // Start the round first so the game view is already populated when it appears.
//            startRoundInteractor.execute();
//            welcomePresenter.prepareSuccessView(new WelcomeOutputData());
//    }

    @Override
    public void switchToStatsView() {
        welcomePresenter.switchToStatsView();
    }

    public void prepareSuccessView(WelcomeOutputData welcomeOutputData) {}
}

