package use_case.resume.delete_resume;

/**
 * Output boundary for the Delete Resume use case.
 */
public interface DeleteResumeOutputBoundary {

  /**
   * Prepares the success view.
   *
   * @param outputData the output data
   */
  void prepareSuccessView(DeleteResumeOutputData outputData);

  /**
   * Prepares the failure view.
   *
   * @param error the error message
   */
  void prepareFailView(String error);
}
