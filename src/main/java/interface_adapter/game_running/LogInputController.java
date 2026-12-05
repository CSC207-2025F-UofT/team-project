package interface_adapter.game_running;

import use_case.log_input.LogInputInputBoundary;
import use_case.log_input.LogInputInputData;

/**
 * The Controller for the Log Input Use Case.
 */
public class LogInputController {
    private final LogInputInputBoundary logInputUseCaseInteractor;

    /**
     * Creates the Log Input Controller.
     * @param logInputUseCaseInteractor the interactor to run the use case
     */
    public LogInputController(LogInputInputBoundary logInputUseCaseInteractor) {
        this.logInputUseCaseInteractor = logInputUseCaseInteractor;
    }

    /**
     * Executes the Log Input use case.
     * @param teamName the name of the team that made the guess
     * @param questionText the question the guess was for
     * @param guess the text the team guessed
     * @param correct whether the guess matched an answer on the board
     * @param pointsAwarded the points the guess earned (0 if wrong)
     */
    public void execute(String teamName, String questionText, String guess, boolean correct, int pointsAwarded) {
        LogInputInputData logInputInputData = new LogInputInputData(teamName, questionText, guess, correct, pointsAwarded);
        logInputUseCaseInteractor.execute(logInputInputData);
    }
}
