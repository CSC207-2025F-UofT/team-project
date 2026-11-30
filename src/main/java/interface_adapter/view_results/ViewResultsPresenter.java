package interface_adapter.view_results;

import java.util.ArrayList;
import java.util.List;

import interface_adapter.ViewManagerModel;
import use_case.view_results.ViewResultsOutputBoundary;
import use_case.view_results.ViewResultsOutputData;

/**
 * Presenter for the View Results use case: turns output data into text for the view.
 */
public class ViewResultsPresenter implements ViewResultsOutputBoundary {
  private final ViewResultsViewModel viewResultsViewModel;
  private final ViewManagerModel viewManagerModel;

  public ViewResultsPresenter(ViewResultsViewModel viewResultsViewModel,
                              ViewManagerModel viewManagerModel) {
    this.viewResultsViewModel = viewResultsViewModel;
    this.viewManagerModel = viewManagerModel;
  }

  @Override
  public void prepareSuccessView(ViewResultsOutputData outputData) {
    final List<String[]> rows = new ArrayList<>();
    for (ViewResultsOutputData.Row row : outputData.getRows()) {
      String mark = "✗";
      if (row.isCorrect()) {
        mark = "✓";
      }
      rows.add(new String[] {
          row.getQuestionText(), row.getYourAnswer(), row.getCorrectAnswer(), mark});
    }

    final ViewResultsState state = viewResultsViewModel.getState();
    state.setQuizName(outputData.getQuizName());
    state.setScoreText("Score: " + outputData.getScore() + " / " + outputData.getTotalQuestions());
    state.setRows(rows);
    state.setErrorMessage("");
    showView();
  }

  @Override
  public void prepareFailView(String errorMessage) {
    final ViewResultsState state = viewResultsViewModel.getState();
    state.setQuizName("");
    state.setScoreText("");
    state.setRows(new ArrayList<>());
    state.setErrorMessage(errorMessage);
    showView();
  }

  private void showView() {
    viewResultsViewModel.firePropertyChanged();
    viewManagerModel.setState(viewResultsViewModel.getViewName());
    viewManagerModel.firePropertyChanged();
  }
}