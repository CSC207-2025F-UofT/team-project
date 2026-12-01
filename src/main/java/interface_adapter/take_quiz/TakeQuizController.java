package interface_adapter.take_quiz;

import use_case.take_quiz.TakeQuizInputBoundary;
import use_case.take_quiz.TakeQuizInputData;

import java.util.List;

/**
 * Turns what the user did on the Take quiz screen into a call to the use case.
 */


public class TakeQuizController {
    private final TakeQuizInputBoundary interactor;

    public TakeQuizController(TakeQuizInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(List<Integer> chosenIndices) {
        interactor.execute(new TakeQuizInputData(chosenIndices));
    }
}
