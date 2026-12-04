package trivia.interface_adapter.view_results;

import trivia.use_case.view_results.ResultsOutputBoundary;
import trivia.use_case.view_results.ResultsOutputData;

import java.util.Map;

public class ResultsPresenter implements ResultsOutputBoundary {

    private final ResultsViewModel resultsViewModel;

    public ResultsPresenter(ResultsViewModel resultsViewModel) {
        this.resultsViewModel = resultsViewModel;
    }

    @Override
    public void prepareResults(ResultsOutputData output) {
        resultsViewModel.setState(new ResultsState());
        resultsViewModel.getState().setParticipantNames(output.getParticipantNames());
        resultsViewModel.getState().setQuiz_name(output.getQuiz_name());
        resultsViewModel.getState().setResultIds(output.getResultIds());
        resultsViewModel.getState().setScores(output.getScores());
        resultsViewModel.getState().setTotalQuestions(output.getTotalQuestions());
        resultsViewModel.notifyStateChanged();

    }

    @Override
    public void prepareError(String message) {
        ResultsState resultsState =  resultsViewModel.getState();
        resultsState.setErrorMessage(message);
        resultsViewModel.notifyStateChanged();
    }

    @Override
    public void prepareQuizList(Map<String, String> available_quizzes) {

    }
}
