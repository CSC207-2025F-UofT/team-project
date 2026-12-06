package interface_adapter.game_running;

import use_case.question_input.QuestionInputInputBoundary;
import use_case.question_input.QuestionInputInputData;

/**
 * The Controller for the Question Input Use Case.
 */
public class QuestionInputController {
    private final QuestionInputInputBoundary questionInputUseCaseInteractor;

    /**
     * Creates the Question Input Controller.
     * @param questionInputUseCaseInteractor the interactor to run the use case
     */
    public QuestionInputController(QuestionInputInputBoundary questionInputUseCaseInteractor) {
        this.questionInputUseCaseInteractor = questionInputUseCaseInteractor;
    }

    /**
     * Executes the Question Input Use Case.
     * @param guessText the text the team typed in as their guess
     */
    public void execute(String guessText) {

        QuestionInputInputData questionInputInputData = new QuestionInputInputData(guessText);

        questionInputUseCaseInteractor.execute(questionInputInputData);
    }
}
