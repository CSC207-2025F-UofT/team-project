package interface_adapter.resume.delete_resume;

import interface_adapter.resume.SavedResumeRow;
import interface_adapter.resume.SavedResumeState;
import interface_adapter.resume.SavedResumeViewModel;
import java.util.List;
import use_case.resume.delete_resume.DeleteResumeOutputBoundary;
import use_case.resume.delete_resume.DeleteResumeOutputData;

/**
 * Presenter for the Delete Resume use case.
 */
public class DeleteResumePresenter implements DeleteResumeOutputBoundary {

  private final SavedResumeViewModel savedResumeViewModel;

  /**
   * Constructs the presenter.
   *
   * @param savedResumeViewModel the view model to update with results
   */
  public DeleteResumePresenter(SavedResumeViewModel savedResumeViewModel) {
    this.savedResumeViewModel = savedResumeViewModel;
  }

  @Override
  public void prepareSuccessView(DeleteResumeOutputData outputData) {
    // Work on a copy so the view model only changes through setState.
    SavedResumeState state = new SavedResumeState(savedResumeViewModel.getState());
    List<SavedResumeRow> resumes = state.getResumes();
    resumes.removeIf(resume -> resume.getId().equals(outputData.getId()));
    state.setResumes(resumes);
    state.setError("");

    savedResumeViewModel.setState(state);
    savedResumeViewModel.notifyListeners();
  }

  @Override
  public void prepareFailView(String error) {
    SavedResumeState state = new SavedResumeState(savedResumeViewModel.getState());
    state.setError(error);

    savedResumeViewModel.setState(state);
    savedResumeViewModel.notifyListeners();
  }
}
