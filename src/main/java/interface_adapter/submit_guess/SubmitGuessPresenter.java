package interface_adapter.submit_guess;

import interface_adapter.ViewManagerModel;
import interface_adapter.finish_round.FinishRoundController;
import interface_adapter.finish_round.FinishRoundState;
import interface_adapter.finish_round.FinishRoundViewModel;
import interface_adapter.welcomeMenu.WelcomeViewModel;
import use_case.submit_guess.SubmitGuessOutputBoundary;
import use_case.submit_guess.SubmitGuessOutputData;

import interface_adapter.game.GameState;
import interface_adapter.game.GameViewModel;

import java.util.ArrayList;

public class SubmitGuessPresenter implements SubmitGuessOutputBoundary {
  private final ViewManagerModel managerModel;
  private final SubmitGuessViewModel viewModel;
//  private final ResultsViewModel resultsViewModel;
//  private final FinishRoundViewModel finishRoundViewModel;
  private final GameViewModel gameViewModel;
  private final FinishRoundController finishRoundController;
  private final WelcomeViewModel welcomeViewModel;

  public SubmitGuessPresenter(ViewManagerModel managerModel, SubmitGuessViewModel viewModel,
                              GameViewModel gameViewModel, FinishRoundController finishRoundController,
                              WelcomeViewModel welcomeViewModel) {
    this.managerModel = managerModel;
    this.viewModel = viewModel;
//    this.finishRoundViewModel = finishRoundViewModel;
    this.gameViewModel = gameViewModel;
    this.finishRoundController = finishRoundController;
    this.welcomeViewModel = welcomeViewModel;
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
      finishRoundController.execute(welcomeViewModel.getState().getUsername(),
              outputData.getRound());

//      FinishRoundState results = finishRoundViewModel.getState();
//      results.setUsername(state.getUsername());
//      results.setWon(outputData.isCorrectGuess());
//      results.
//
//      ResultsState results = resultsViewModel.getState();
//      results.setGuessesUsed(outputData.getPreviouslyGuessed().size());
//      results.setGuesses(new ArrayList<>(outputData.getPreviouslyGuessed()));
//
//      results.setCorrectCity(outputData.getCorrectCityName());
//
//      resultsViewModel.notifyStateChanged();
//
//      finishRoundViewModel.notifyStateChanged();
//
//      managerModel.setState(ResultsViewModel.VIEW_NAME);
//      managerModel.notifyViewChanged();
    }
  }
}
