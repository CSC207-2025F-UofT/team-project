package trivia.interface_adapter.view_results;

import trivia.use_case.view_results.ResultsInputBoundary;
import trivia.use_case.view_results.ResultsInputData;

/**
 * The controller for the Quiz Results use case.
 */
public class ResultsController {

    private final ResultsInputBoundary resultsInteractor;

    public ResultsController(ResultsInputBoundary resultsInteractor) {
        this.resultsInteractor = resultsInteractor;
    }

    /**
     * Executes the Quiz Results use case.
     */
    public void execute(String quiz_id) {
        final ResultsInputData resultsInputData = new ResultsInputData(quiz_id);

        resultsInteractor.getResults(resultsInputData);
    }
}
