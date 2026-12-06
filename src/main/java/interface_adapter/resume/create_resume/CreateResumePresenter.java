package interface_adapter.resume.create_resume;

import interface_adapter.ViewManagerModel;
import interface_adapter.resume.CompletedResumeViewModel;
import interface_adapter.resume.ResumeBuilderViewModel;
import interface_adapter.resume.ResumeSaveScreens;
import use_case.resume.create_resume.CreateResumeOutputBoundary;
import use_case.resume.create_resume.CreateResumeOutputData;

/**
 * Presenter for the Create Resume use case. On success it shows the saved resumes list; on failure
 * it keeps the unsaved resume on the review screen so the student can fix the problem and retry.
 */
public class CreateResumePresenter implements CreateResumeOutputBoundary {

  private final ResumeSaveScreens screens;

  /**
   * Constructs the presenter.
   *
   * @param resumeBuilderViewModel the builder screen
   * @param completedResumeViewModel the review screen holding the unsaved resume
   * @param viewManagerModel switches between the resume screens
   */
  public CreateResumePresenter(
      ResumeBuilderViewModel resumeBuilderViewModel,
      CompletedResumeViewModel completedResumeViewModel,
      ViewManagerModel viewManagerModel) {
    this.screens =
        new ResumeSaveScreens(resumeBuilderViewModel, completedResumeViewModel, viewManagerModel);
  }

  @Override
  public void prepareSuccessView(CreateResumeOutputData outputData) {
    screens.showSaved(true);
  }

  @Override
  public void prepareFailView(String error) {
    screens.showFailure(error);
  }
}
