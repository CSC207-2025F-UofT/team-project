package interface_adapter.submit_guess;

import entity.Round;
import interface_adapter.ViewManagerModel;
import use_case.submit_guess.SubmitGuessOutputBoundary;
import use_case.submit_guess.SubmitGuessOutputData;

import java.util.ArrayList;

public class SubmitGuessPresenter implements SubmitGuessOutputBoundary {
  private final ViewManagerModel managerModel;
  private final SubmitGuessViewModel viewModel;
  private final ResultsViewModel resultsViewModel;

  public SubmitGuessPresenter(ViewManagerModel managerModel, SubmitGuessViewModel viewModel, ResultsViewModel resultsViewModel) {
    this.managerModel = managerModel;
    this.viewModel = viewModel;
    this.resultsViewModel = resultsViewModel;
  }

  @Override
  public void prepareFailView(String failure) {
    SubmitGuessState state = viewModel.getState();
    state.setFailure(failure);
    viewModel.notifyStateChanged();
  }

  @Override
  public void prepareSuccessView(SubmitGuessOutputData outputData) {
    SubmitGuessState state = viewModel.getState();
    state.setPreviouslyGuessed(outputData.getPreviouslyGuessed());
    state.setGuessesRemaining(outputData.getGuessesRemaining());
    state.setZoomStep(outputData.getZoomStep());
    state.setFailure(null);
    viewModel.notifyStateChanged();

    boolean roundOver = outputData.isCorrectGuess() || outputData.getGuessesRemaining() == 0;

    if (roundOver) {
      ResultsState results = resultsViewModel.getState();
      results.setWin(outputData.isCorrectGuess());
      results.setGuessesUsed(outputData.getPreviouslyGuessed().size());
      results.setUsername(state.getUsername());
      results.setGuesses(new ArrayList<>(outputData.getPreviouslyGuessed()));

      Round round = state.getRound();
      results.setCorrectCity(round == null ? "" : round.getTarget().getName());

      resultsViewModel.notifyStateChanged();

      managerModel.setState(ResultsViewModel.VIEW_NAME);
      managerModel.notifyViewChanged();
    }
  }
}
