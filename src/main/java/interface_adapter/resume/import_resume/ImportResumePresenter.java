package interface_adapter.resume.import_resume;

import interface_adapter.ViewManagerModel;
import interface_adapter.resume.CompletedResumeViewModel;
import interface_adapter.resume.ResumeBuilderViewModel;
import interface_adapter.resume.ResumeSaveScreens;
import use_case.resume.import_resume.ImportResumeOutputBoundary;
import use_case.resume.import_resume.ImportResumeOutputData;

/**
 * Presenter for the Import Resume use case. On success it shows the saved resumes list; on failure
 * it keeps the unsaved resume on the review screen so the student can fix the problem and retry.
 */
public class ImportResumePresenter implements ImportResumeOutputBoundary {

  private final ResumeSaveScreens screens;

  /**
   * Constructs the presenter.
   *
   * @param resumeBuilderViewModel the builder screen
   * @param completedResumeViewModel the review screen holding the unsaved resume
   * @param viewManagerModel switches between the resume screens
   */
  public ImportResumePresenter(
      ResumeBuilderViewModel resumeBuilderViewModel,
      CompletedResumeViewModel completedResumeViewModel,
      ViewManagerModel viewManagerModel) {
    this.screens =
        new ResumeSaveScreens(resumeBuilderViewModel, completedResumeViewModel, viewManagerModel);
  }

  @Override
  public void prepareSuccessView(ImportResumeOutputData outputData) {
    screens.showSaved(false);
  }

  @Override
  public void prepareFailView(String error) {
    screens.showFailure(error);
  }
}
