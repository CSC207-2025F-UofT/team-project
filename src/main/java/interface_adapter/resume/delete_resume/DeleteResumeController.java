package interface_adapter.resume.delete_resume;

import use_case.resume.delete_resume.DeleteResumeInputBoundary;
import use_case.resume.delete_resume.DeleteResumeInputData;

/**
 * Controller for the Delete Resume use case.
 */
public class DeleteResumeController {

  private final DeleteResumeInputBoundary deleteResumeUseCase;

  /**
   * Constructs the controller.
   *
   * @param deleteResumeUseCase the interactor to delegate to
   */
  public DeleteResumeController(
      DeleteResumeInputBoundary deleteResumeUseCase) {
    this.deleteResumeUseCase = deleteResumeUseCase;
  }

  /**
   * Executes the Delete Resume use case.
   *
   * @param id the id of the Resume to delete
   */
  public void deleteResume(String id) {
    DeleteResumeInputData inputData =
        new DeleteResumeInputData(id);

    deleteResumeUseCase.execute(inputData);
  }
}
