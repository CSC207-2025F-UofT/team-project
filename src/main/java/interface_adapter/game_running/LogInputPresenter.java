package interface_adapter.game_running;

import use_case.log_input.LogInputOutputBoundary;

/**
 * The Presenter for the Log Input Use Case.
 * Logging is entirely back end, so nothing in the view changes.
 */
public class LogInputPresenter implements LogInputOutputBoundary {

    @Override
    public void prepareSuccessView() {
        System.out.println("Guess logged");
    }

    @Override
    public void prepareFailView(String errorMessage) {
        System.out.println("Log failed: " + errorMessage);
    }
}
