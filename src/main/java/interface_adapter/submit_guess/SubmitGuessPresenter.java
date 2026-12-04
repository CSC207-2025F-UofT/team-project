package interface_adapter.submit_guess;

import use_case.submit_guess.SubmitGuessOutputBoundary;
import use_case.submit_guess.SubmitGuessOutputData;

import interface_adapter.game.GameState;
import interface_adapter.game.GameViewModel;
import interface_adapter.game_flow.GameMediator;

/**
 * Presenter for the submit guess use case
 */
public class SubmitGuessPresenter implements SubmitGuessOutputBoundary {
  private final SubmitGuessViewModel viewModel;
  private final GameViewModel gameViewModel;
  private final GameMediator mediator;

  public SubmitGuessPresenter(SubmitGuessViewModel viewModel, GameViewModel gameViewModel,
                              GameMediator mediator) {
    this.viewModel = viewModel;
    this.gameViewModel = gameViewModel;
    this.mediator = mediator;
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
      mediator.roundFinished(outputData.getRound(), outputData.getCorrectCityName());
    }
  }
}
