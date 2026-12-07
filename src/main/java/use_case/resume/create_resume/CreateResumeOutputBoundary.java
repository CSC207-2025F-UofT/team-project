package use_case.resume.create_resume;

/**
 * Output boundary for the Create Resume use case.
 */
public interface CreateResumeOutputBoundary {

  /**
   * Prepares the success view.
   *
   * @param outputData the output data
   */
  void prepareSuccessView(CreateResumeOutputData outputData);

  /**
   * Prepares the failure view.
   *
   * @param error the error message
   */
  void prepareFailView(String error);
}