package interface_adapter.welcomeMenu;

import use_case.welcomeMenu.WelcomeInputBoundary;

public class WelcomeController {
    /**
     * The controller for the Welcome menu.
     */
    private final WelcomeInputBoundary welcomeUseCaseInteractor;

    public WelcomeController(WelcomeInputBoundary welcomeUseCaseInteractor) {
        this.welcomeUseCaseInteractor = welcomeUseCaseInteractor;
    }

    /**
     * Starts the game for the user pressing play.
     */
    public void startGame(){
        welcomeUseCaseInteractor.startGame();
    }

//    /**
//     * Switches to the stats view.
//     */
//    public void switchToStatsView(){
//        welcomeUseCaseInteractor.switchToStatsView();
//    }
}
