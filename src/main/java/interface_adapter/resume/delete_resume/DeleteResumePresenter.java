package interface_adapter.resume.delete_resume;

import entity.Resume;
import interface_adapter.resume.SavedResumeState;
import interface_adapter.resume.SavedResumeViewModel;
import java.util.ArrayList;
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

    SavedResumeState state = savedResumeViewModel.getState();

    List<Resume> resumes = new ArrayList<>(state.getResumes());

    resumes.removeIf(resume ->
        resume.getId().equals(outputData.getId()));

    state.setResumes(resumes);
    state.setError("");

    savedResumeViewModel.setState(state);
    savedResumeViewModel.notifyListeners();
  }

  @Override
  public void prepareFailView(String error) {

    SavedResumeState state = savedResumeViewModel.getState();

    state.setError(error);

    savedResumeViewModel.setState(state);
    savedResumeViewModel.notifyListeners();
  }
}
