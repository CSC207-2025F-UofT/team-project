package use_case.resume.view_resume;

import entity.Resume;
import entity.User;
import java.util.List;

/**
 * Interactor for the View Resume use case.
 */
public class ViewResumeInteractor implements ViewResumeInputBoundary {

  private final ViewResumeDataAccessInterface resumeDataAccessObject;
  private final ViewResumeOutputBoundary outputBoundary;
  private final User owner;

  /**
   * Constructs the interactor.
   *
   * @param resumeDataAccessObject the DAO used to fetch the resumes
   * @param outputBoundary the presenter to notify of the result
   * @param owner the owner of the resume
   */
  public ViewResumeInteractor(
      ViewResumeDataAccessInterface resumeDataAccessObject,
      ViewResumeOutputBoundary outputBoundary,
      User owner) {
    this.resumeDataAccessObject = resumeDataAccessObject;
    this.outputBoundary = outputBoundary;
    this.owner = owner;
  }

  @Override
  public void execute() {
    List<Resume> resumes = resumeDataAccessObject.findAllByOwner(owner.getUserId());
    outputBoundary.prepareSuccessView(new ViewResumeOutputData(resumes));
  }
}
