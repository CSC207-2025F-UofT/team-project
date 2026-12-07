package use_case.resume.import_resume;

/**
 * Output boundary for the Import Resume use case.
 */
public interface ImportResumeOutputBoundary {

  /**
   * Prepares the success view.
   *
   * @param outputData the output data
   */
  void prepareSuccessView(ImportResumeOutputData outputData);

  /**
   * Prepares the failure view.
   *
   * @param error the error message
   */
  void prepareFailView(String error);
}
