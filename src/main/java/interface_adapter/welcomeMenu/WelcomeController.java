package interface_adapter.welcomeMenu;

import use_case.welcomeMenu.WelcomeInputBoundary;
import use_case.welcomeMenu.WelcomeInputData;

public class WelcomeController {
    /**
     * The controller for the Welcome menu.
     */
    private final WelcomeInputBoundary welcomeUseCaseInteractor;

    public WelcomeController(WelcomeInputBoundary welcomeUseCaseInteractor) {
        this.welcomeUseCaseInteractor = welcomeUseCaseInteractor;
    }

    /**
     * Starts the game.
     * @param username the username of the player pressing play.
     */
    public void startGame(String username){
        welcomeUseCaseInteractor.startGame(new WelcomeInputData(username));
    }

    /**
     * Switches to the stats view.
     */
    public void switchToStatsView(){
        welcomeUseCaseInteractor.switchToStatsView();
    }
}
