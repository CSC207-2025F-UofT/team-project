package interface_adapter.resume.create_resume;

import interface_adapter.resume.CompletedResumeState;
import interface_adapter.resume.CompletedResumeViewModel;
import interface_adapter.resume.ResumeBuilderState;
import interface_adapter.resume.ResumeBuilderViewModel;
import use_case.resume.create_resume.CreateResumeOutputBoundary;
import use_case.resume.create_resume.CreateResumeOutputData;

/**
 * Presenter for the Create Resume use case.
 */
public class CreateResumePresenter implements CreateResumeOutputBoundary {

  private final ResumeBuilderViewModel resumeBuilderViewModel;
  private final CompletedResumeViewModel completedResumeViewModel;

  /**
   * Constructs the presenter.
   *
   * @param resumeBuilderViewModel the builder view model to update on failure
   * @param completedResumeViewModel the completed view model to update on success
   */
  public CreateResumePresenter(
      ResumeBuilderViewModel resumeBuilderViewModel,
      CompletedResumeViewModel completedResumeViewModel) {
    this.resumeBuilderViewModel = resumeBuilderViewModel;
    this.completedResumeViewModel = completedResumeViewModel;
  }

  @Override
  public void prepareSuccessView(CreateResumeOutputData outputData) {

    ResumeBuilderState builderState =
        resumeBuilderViewModel.getState();

    CompletedResumeState completedState =
        new CompletedResumeState();

    completedState.setId(outputData.getId());
    completedState.setName(outputData.getName());
    completedState.setDate(outputData.getDate());
    completedState.setPdf(builderState.getPdf());

    completedResumeViewModel.setState(completedState);
    completedResumeViewModel.notifyListeners();

    builderState.setError("");
    resumeBuilderViewModel.setState(builderState);
    resumeBuilderViewModel.notifyListeners();
  }

  @Override
  public void prepareFailView(String error) {

    ResumeBuilderState builderState =
        resumeBuilderViewModel.getState();

    builderState.setError(error);

    resumeBuilderViewModel.setState(builderState);
    resumeBuilderViewModel.notifyListeners();
  }
}
