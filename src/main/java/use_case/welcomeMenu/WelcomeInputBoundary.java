package use_case.welcomeMenu;

import use_case.welcomeMenu.WelcomeInputData;

public interface WelcomeInputBoundary {
    /**
     * Executes use case 2.
     * @param welcomeInputData the input data
     */
    void startGame(WelcomeInputData welcomeInputData);


    /**
     * Executes the switch to welcome view.
     */
    void switchToStatsView();
}
