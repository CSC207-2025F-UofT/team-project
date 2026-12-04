package interface_adapter.play_quiz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import interface_adapter.ViewManagerModel;
import use_case.play_quiz.QuestionOutputData;
import use_case.play_quiz.QuizCompletedOutputData;

class PlayQuizPresenterTest {
  private static final String BACK_VIEW = "browse";

  private PlayQuizViewModel viewModel;
  private ViewManagerModel viewManagerModel;
  private PlayQuizPresenter presenter;

  @BeforeEach
  void setUp() {
    viewModel = new PlayQuizViewModel();
    viewManagerModel = new ViewManagerModel();
    viewManagerModel.setState(BACK_VIEW);
    presenter = new PlayQuizPresenter(viewModel, viewManagerModel, BACK_VIEW);
  }

  @Test
  void questionViewShowsQuestionAndSwitchesToPlayScreen() {
    presenter.prepareQuestionView(new QuestionOutputData("Capitals", "Capital of Canada?",
        List.of("Toronto", "Ottawa"), 1, 2));

    final PlayQuizState state = viewModel.getState();
    assertEquals("Capitals", state.getQuizName());
    assertEquals("Capital of Canada?", state.getQuestionText());
    assertEquals("Question 1 of 2", state.getProgressText());
    assertEquals("Next", state.getActionButtonText());
    assertEquals(PlayQuizViewModel.VIEW_NAME, viewManagerModel.getState());
  }

  @Test
  void lastQuestionSaysSubmit() {
    presenter.prepareQuestionView(new QuestionOutputData("Capitals", "Capital of France?",
        List.of("Paris", "Lyon"), 2, 2));

    assertEquals("Submit", viewModel.getState().getActionButtonText());
  }

  @Test
  void completedViewShowsScoreAndKeepsQuizIdForPlayAgain() {
    presenter.prepareQuizCompletedView(new QuizCompletedOutputData("attempt-1", "q1", "Capitals", 1, 2));

    final PlayQuizState state = viewModel.getState();
    assertTrue(state.isFinished());
    assertEquals("You scored 1 out of 2.", state.getResultText());
    assertEquals("q1", state.getQuizId());
    assertEquals("attempt-1", state.getAttemptId());
  }

  @Test
  void failViewSwitchesToPlayScreenSoTheMessageIsVisible() {
    presenter.prepareFailView("This quiz has no questions.");

    assertEquals("This quiz has no questions.", viewModel.getState().getErrorMessage());
    assertEquals(PlayQuizViewModel.VIEW_NAME, viewManagerModel.getState());
  }

  @Test
  void quitViewResetsScreenAndGoesBack() {
    presenter.prepareQuestionView(new QuestionOutputData("Capitals", "Capital of Canada?",
        List.of("Toronto", "Ottawa"), 1, 2));

    presenter.prepareQuitView();

    assertEquals("", viewModel.getState().getQuestionText());
    assertFalse(viewModel.getState().isFinished());
    assertEquals(BACK_VIEW, viewManagerModel.getState());
  }
}