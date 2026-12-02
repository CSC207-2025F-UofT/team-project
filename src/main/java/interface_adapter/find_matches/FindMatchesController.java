package interface_adapter.find_matches;

import entity.QuizResult;
import use_case.find_matches.FindMatchesInputBoundary;
import use_case.find_matches.FindMatchesInputData;

public class FindMatchesController {

    private final FindMatchesInputBoundary interactor;

    public FindMatchesController(
            FindMatchesInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(QuizResult currentResult) {
        FindMatchesInputData inputData =
                new FindMatchesInputData(currentResult);

        interactor.execute(inputData);
    }
}
