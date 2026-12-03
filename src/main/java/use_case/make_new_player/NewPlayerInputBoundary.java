package use_case.make_new_player;

/**
 * input boundary for the new player use case
 */
public interface NewPlayerInputBoundary {
    /**
     * Executes use case 1.
     * @param newPlayerInputData the input data
     */
    void execute(NewPlayerInputData newPlayerInputData);

    /**
     * Executes the switch to welcome view.
     */
    void switchToWelcomeView();
}
