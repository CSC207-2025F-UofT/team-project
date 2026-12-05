package use_case.resume.delete_resume;

import entity.Resume;
import java.util.Optional;

/**
 * Interactor for the Delete Resume use case.
 */
public class DeleteResumeInteractor implements DeleteResumeInputBoundary {

  private final DeleteResumeDataAccessInterface resumeDataAccessObject;
  private final DeleteResumeOutputBoundary outputBoundary;

  /**
   * Constructs the interactor.
   *
   * @param resumeDataAccessObject the DAO used to delete the resume
   * @param outputBoundary the presenter to notify of the result
   */
  public DeleteResumeInteractor(
      DeleteResumeDataAccessInterface resumeDataAccessObject,
      DeleteResumeOutputBoundary outputBoundary) {
    this.resumeDataAccessObject = resumeDataAccessObject;
    this.outputBoundary = outputBoundary;
  }

  @Override
  public void execute(DeleteResumeInputData inputData) {

    String id = inputData.getId();

    if (id == null || id.isBlank()) {
      outputBoundary.prepareFailView("Resume ID cannot be empty.");
      return;
    }

    Optional<Resume> resume = resumeDataAccessObject.findById(id);

    if (resume.isEmpty()) {
      outputBoundary.prepareFailView("Resume not found.");
      return;
    }

    resumeDataAccessObject.delete(id);

    DeleteResumeOutputData outputData =
        new DeleteResumeOutputData(id);

    outputBoundary.prepareSuccessView(outputData);
  }
}
