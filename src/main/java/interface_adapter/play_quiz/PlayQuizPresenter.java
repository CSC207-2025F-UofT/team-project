package interface_adapter.play_quiz;

import interface_adapter.ViewManagerModel;
import use_case.play_quiz.PlayQuizOutputBoundary;
import use_case.play_quiz.QuestionOutputData;
import use_case.play_quiz.QuizCompletedOutputData;

/**
 * Presenter for the Play Quiz use case: turns output data into text for the view.
 */
public class PlayQuizPresenter implements PlayQuizOutputBoundary {
  private final PlayQuizViewModel playQuizViewModel;
  private final ViewManagerModel viewManagerModel;
  private final String backViewName;

  /**
   * Creates the presenter.
   * @param playQuizViewModel the Play Quiz view model
   * @param viewManagerModel switches between screens
   * @param backViewName the screen the Back button goes to
   */
  public PlayQuizPresenter(PlayQuizViewModel playQuizViewModel, ViewManagerModel viewManagerModel,
                           String backViewName) {
    this.playQuizViewModel = playQuizViewModel;
    this.viewManagerModel = viewManagerModel;
    this.backViewName = backViewName;
  }

  @Override
  public void prepareQuestionView(QuestionOutputData outputData) {
    final int number = outputData.getQuestionNumber();
    final int total = outputData.getTotalQuestions();

    final PlayQuizState state = playQuizViewModel.getState();
    state.setQuizName(outputData.getQuizName());
    state.setQuestionText(outputData.getQuestionText());
    state.setChoices(outputData.getChoices());
    state.setProgressText("Question " + number + " of " + total);
    state.setQuestionNumber(number);
    state.setTotalQuestions(total);
    if (number == total) {
      state.setActionButtonText("Submit");
    }
    else {
      state.setActionButtonText("Next");
    }
    state.setErrorMessage("");
    state.setFinished(false);
    state.setResultText("");
    state.setAttemptId("");
    playQuizViewModel.firePropertyChanged();

    viewManagerModel.setState(playQuizViewModel.getViewName());
    viewManagerModel.firePropertyChanged();
  }

  @Override
  public void prepareQuizCompletedView(QuizCompletedOutputData outputData) {
    final PlayQuizState state = playQuizViewModel.getState();
    state.setFinished(true);
    state.setResultText("You scored " + outputData.getScore()
        + " out of " + outputData.getTotalQuestions() + ".");
    state.setAttemptId(outputData.getAttemptId());
    state.setQuizId(outputData.getQuizId());
    state.setErrorMessage("");
    playQuizViewModel.firePropertyChanged();
  }

  @Override
  public void prepareFailView(String errorMessage) {
    final PlayQuizState state = playQuizViewModel.getState();
    state.setErrorMessage(errorMessage);
    playQuizViewModel.firePropertyChanged();

    // A quiz started from another screen (e.g. Browse) can fail before this screen is showing,
    // so switch to it to make sure the player sees the message.
    viewManagerModel.setState(playQuizViewModel.getViewName());
    viewManagerModel.firePropertyChanged();
  }

  @Override
  public void prepareQuitView() {
    playQuizViewModel.setState(new PlayQuizState());
    playQuizViewModel.firePropertyChanged();

    viewManagerModel.setState(backViewName);
    viewManagerModel.firePropertyChanged();
  }
}