package interface_adapter.resume.view_resume;

import interface_adapter.resume.SavedResumeState;
import interface_adapter.resume.SavedResumeViewModel;
import use_case.resume.view_resume.ViewResumeOutputBoundary;
import use_case.resume.view_resume.ViewResumeOutputData;

/**
 * Presenter for the View Resume use case.
 */
public class ViewResumePresenter implements ViewResumeOutputBoundary {

  private final SavedResumeViewModel savedResumeViewModel;

  /**
   * Constructs the presenter.
   *
   * @param savedResumeViewModel the view model to update with resumes
   */
  public ViewResumePresenter(SavedResumeViewModel savedResumeViewModel) {
    this.savedResumeViewModel = savedResumeViewModel;
  }

  @Override
  public void prepareSuccessView(ViewResumeOutputData outputData) {

    SavedResumeState state = new SavedResumeState();

    state.setResumes(outputData.getResumes());
    state.setError("");

    savedResumeViewModel.setState(state);
    savedResumeViewModel.notifyListeners();
  }
}
