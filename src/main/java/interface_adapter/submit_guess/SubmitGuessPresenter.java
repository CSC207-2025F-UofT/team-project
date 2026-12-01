package interface_adapter.submit_guess;

import entity.GuessResult;
import interface_adapter.ViewManagerModel;
import use_case.submit_guess.SubmitGuessOutputBoundary;
import use_case.submit_guess.SubmitGuessOutputData;

import interface_adapter.game.GameState;
import interface_adapter.game.GameViewModel;

import java.util.ArrayList;
import java.util.List;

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
    game.setGuessResults(outputData.getPreviouslyGuessed());
    game.setAttemptsLeft(outputData.getGuessesRemaining());
    game.setMessage(outputData.isCorrectGuess() ? "Correct!" : "Not quite, zooming out...");
    gameViewModel.firePropertyChanged();

    if (outputData.isRoundOver()) {
      List<String> guessNames = new ArrayList<>();
      for (GuessResult result : outputData.getPreviouslyGuessed()) {
        guessNames.add(result.getName());
      }

      ResultsState results = resultsViewModel.getState();
      results.setWin(outputData.isCorrectGuess());
      results.setGuessesUsed(guessNames.size());
      results.setUsername(state.getUsername());
      results.setGuesses(guessNames);
      results.setCorrectCity(outputData.getCorrectCityName());

      resultsViewModel.notifyStateChanged();

      managerModel.setState(ResultsViewModel.VIEW_NAME);
      managerModel.notifyViewChanged();
    }
  }
}
