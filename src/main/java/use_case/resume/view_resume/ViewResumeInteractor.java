package use_case.resume.view_resume;

import entity.Resume;
import entity.User;
import java.util.ArrayList;
import java.util.List;
import use_case.resume.ResumeDataAccessException;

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
    List<Resume> resumes;
    try {
      resumes = resumeDataAccessObject.findAllByOwner(owner.getUserId());
    } catch (ResumeDataAccessException exception) {
      outputBoundary.prepareFailView(exception.getMessage());
      return;
    }
    List<ResumeSummary> summaries = new ArrayList<>();
    for (Resume resume : resumes) {
      summaries.add(new ResumeSummary(
          resume.getId(), resume.getName(), resume.getDate(), resume.getPdf()));
    }
    outputBoundary.prepareSuccessView(new ViewResumeOutputData(summaries));
  }
}
