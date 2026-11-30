package interface_adapter.submit_guess;

import interface_adapter.ViewManagerModel;
import use_case.submit_guess.SubmitGuessOutputBoundary;
import use_case.submit_guess.SubmitGuessOutputData;

import interface_adapter.game.GameState;
import interface_adapter.game.GameViewModel;

import java.util.ArrayList;

public class SubmitGuessPresenter implements SubmitGuessOutputBoundary {
  private final ViewManagerModel managerModel;
  private final SubmitGuessViewModel viewModel;
  private final ResultsViewModel resultsViewModel;
  private final GameViewModel gameViewModel;

  public SubmitGuessPresenter(ViewManagerModel managerModel, SubmitGuessViewModel viewModel,
                              ResultsViewModel resultsViewModel, GameViewModel gameViewModel) {
    this.managerModel = managerModel;
    this.viewModel = viewModel;
    this.resultsViewModel = resultsViewModel;
    this.gameViewModel = gameViewModel;
  }

  @Override
  public void prepareFailView(String failure) {
    SubmitGuessState state = viewModel.getState();
    state.setFailure(failure);
    viewModel.notifyStateChanged();

    gameViewModel.getState().setMessage(failure);
    gameViewModel.firePropertyChanged();
  }

  @Override
  public void prepareSuccessView(SubmitGuessOutputData outputData) {
    SubmitGuessState state = viewModel.getState();
    state.setPreviouslyGuessed(outputData.getPreviouslyGuessed());
    state.setGuessesRemaining(outputData.getGuessesRemaining());
    state.setZoomStep(outputData.getZoomStep());
    state.setFailure(null);
    viewModel.notifyStateChanged();

    GameState game = gameViewModel.getState();
    if (!outputData.getImageURL().isEmpty()) {
      game.addImageURL(outputData.getImageURL());
    }
    game.setAttemptsLeft(outputData.getGuessesRemaining());
    game.setMessage(outputData.isCorrectGuess() ? "Correct!" : "Not quite, zooming out...");
    gameViewModel.firePropertyChanged();

    boolean roundOver = outputData.isCorrectGuess() || outputData.getGuessesRemaining() == 0;

    if (roundOver) {
      ResultsState results = resultsViewModel.getState();
      results.setWin(outputData.isCorrectGuess());
      results.setGuessesUsed(outputData.getPreviouslyGuessed().size());
      results.setUsername(state.getUsername());
      results.setGuesses(new ArrayList<>(outputData.getPreviouslyGuessed()));

      results.setCorrectCity(outputData.getCorrectCityName());

      resultsViewModel.notifyStateChanged();

      managerModel.setState(ResultsViewModel.VIEW_NAME);
      managerModel.notifyViewChanged();
    }
  }
}
