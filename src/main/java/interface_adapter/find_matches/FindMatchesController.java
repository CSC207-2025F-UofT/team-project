package interface_adapter.find_matches;

import use_case.QuizResultData;
import use_case.find_matches.FindMatchesInputBoundary;
import use_case.find_matches.FindMatchesInputData;

public class FindMatchesController {

    private final FindMatchesInputBoundary interactor;

    public FindMatchesController(
            FindMatchesInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(QuizResultData currentResult) {
        FindMatchesInputData inputData =
                new FindMatchesInputData(currentResult);

        interactor.execute(inputData);
    }
}
