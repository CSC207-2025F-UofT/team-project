package interface_adapter.resume;

import interface_adapter.ViewManagerModel;

/**
 * Updates the resume screens after the student confirms Save Resume. The create and import
 * presenters share this so both flows behave the same way.
 */
public final class ResumeSaveScreens {

  private final ResumeBuilderViewModel builderViewModel;
  private final CompletedResumeViewModel reviewViewModel;
  private final ViewManagerModel viewManagerModel;

  /**
   * Creates the helper.
   *
   * @param builderViewModel the builder screen, cleared after a built resume is saved
   * @param reviewViewModel the review screen that holds the unsaved resume
   * @param viewManagerModel switches between the resume screens
   */
  public ResumeSaveScreens(
      ResumeBuilderViewModel builderViewModel,
      CompletedResumeViewModel reviewViewModel,
      ViewManagerModel viewManagerModel) {
    this.builderViewModel = builderViewModel;
    this.reviewViewModel = reviewViewModel;
    this.viewManagerModel = viewManagerModel;
  }

  /**
   * Shows the saved resumes list after a successful save.
   *
   * @param clearBuilder whether the builder's draft was just saved and should be reset
   */
  public void showSaved(boolean clearBuilder) {
    reviewViewModel.setState(new CompletedResumeState());
    reviewViewModel.notifyListeners();

    if (clearBuilder) {
      builderViewModel.setState(new ResumeBuilderState());
      builderViewModel.notifyListeners();
    }

    viewManagerModel.setState(SavedResumeViewModel.VIEW_NAME);
    viewManagerModel.firePropertyChanged();
  }

  /**
   * Keeps the unsaved resume on the review screen and explains why it was not saved.
   *
   * @param error the message to show the student
   */
  public void showFailure(String error) {
    CompletedResumeState state = new CompletedResumeState(reviewViewModel.getState());
    state.setError(error);
    reviewViewModel.setState(state);
    reviewViewModel.notifyListeners();
  }
}
