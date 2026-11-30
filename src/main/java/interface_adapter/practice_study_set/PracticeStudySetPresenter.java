package interface_adapter.practice_study_set;

import interface_adapter.ViewManagerModel;
import use_case.practice_study_set.PracticeStudySetOutputBoundary;
import use_case.practice_study_set.PracticeStudySetOutputData;
import use_case.practice_study_set.PracticeSummaryOutputData;

/**
 * Turns the Practice Study Set use case's results into updates to the view model,
 * and switches the Review tab between the practice and summary views.
 */
public class PracticeStudySetPresenter implements PracticeStudySetOutputBoundary {
  private final PracticeStudySetViewModel viewModel;
  private final ViewManagerModel reviewViewManagerModel;

  /**
   * Creates the presenter.
   *
   * @param viewModel              the practice views' view model
   * @param reviewViewManagerModel switches between the views in the Review tab
   */
  public PracticeStudySetPresenter(PracticeStudySetViewModel viewModel,
                                   ViewManagerModel reviewViewManagerModel) {
    this.viewModel = viewModel;
    this.reviewViewManagerModel = reviewViewManagerModel;
  }

  /**
   * Shows a flashcard, question side up, in the practice view.
   *
   * @param outputData the flashcard to show and the user's place in the session
   */
  @Override
  public void prepareCardView(PracticeStudySetOutputData outputData) {
    viewModel.getState().showCard(outputData.getStudySetName(), outputData.getQuestion(),
        outputData.getAnswer(), outputData.getCardNumber(), outputData.getCardCount(),
        resultLabel(outputData.getResult()), outputData.hasPrevious(), outputData.hasNext());
    viewModel.firePropertyChanged();
    reviewViewManagerModel.setActiveView(PracticeStudySetViewModel.VIEW_NAME);
  }

  /**
   * Shows the end-of-session summary.
   *
   * @param outputData how many flashcards were marked "Got it" and "Still learning"
   */
  @Override
  public void prepareSummaryView(PracticeSummaryOutputData outputData) {
    viewModel.getState().showSummary(outputData.getStudySetName(), outputData.getGotItCount(),
        outputData.getStillLearningCount(), outputData.getCardCount());
    viewModel.firePropertyChanged();
    reviewViewManagerModel.setActiveView(PracticeStudySetViewModel.SUMMARY_VIEW_NAME);
  }

  /**
   * Puts the error into the state for the current view to show.
   *
   * @param errorMessage the message to show the user
   */
  @Override
  public void prepareFailView(String errorMessage) {
    viewModel.getState().setErrorMessage(errorMessage);
    viewModel.firePropertyChanged();
  }

  private static String resultLabel(Boolean result) {
    if (result == null) {
      return "";
    }
    return result ? "Marked: Got it" : "Marked: Still learning";
  }
}
