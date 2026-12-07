package use_case.resume.delete_resume;

import entity.Resume;
import entity.User;
import java.util.Optional;
import use_case.resume.ResumeDataAccessException;

/**
 * Interactor for the Delete Resume use case.
 */
public class DeleteResumeInteractor implements DeleteResumeInputBoundary {

  private final DeleteResumeDataAccessInterface resumeDataAccessObject;
  private final DeleteResumeOutputBoundary outputBoundary;
  private final User owner;

  /**
   * Constructs the interactor.
   *
   * @param resumeDataAccessObject the DAO used to delete the resume
   * @param outputBoundary the presenter to notify of the result
   * @param owner the signed-in student; only their own resumes can be deleted
   */
  public DeleteResumeInteractor(
      DeleteResumeDataAccessInterface resumeDataAccessObject,
      DeleteResumeOutputBoundary outputBoundary,
      User owner) {
    this.resumeDataAccessObject = resumeDataAccessObject;
    this.outputBoundary = outputBoundary;
    this.owner = owner;
  }

  @Override
  public void execute(DeleteResumeInputData inputData) {

    String id = inputData.getId();

    if (id == null || id.isBlank()) {
      outputBoundary.prepareFailView("Resume ID cannot be empty.");
      return;
    }

    try {
      Optional<Resume> resume = resumeDataAccessObject.findById(id);

      // Another student's resume is treated as missing, so its existence is not revealed.
      if (resume.isEmpty()
          || !resume.get().getOwner().getUserId().equals(owner.getUserId())) {
        outputBoundary.prepareFailView("Resume not found.");
        return;
      }

      resumeDataAccessObject.delete(id);
    } catch (ResumeDataAccessException exception) {
      outputBoundary.prepareFailView(exception.getMessage());
      return;
    }

    DeleteResumeOutputData outputData =
        new DeleteResumeOutputData(id);

    outputBoundary.prepareSuccessView(outputData);
  }
}
