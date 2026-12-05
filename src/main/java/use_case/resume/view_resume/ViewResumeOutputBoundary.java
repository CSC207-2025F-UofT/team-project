package use_case.resume.view_resume;

/**
 * Output boundary for the View Resume use case.
 */
public interface ViewResumeOutputBoundary {

  /**
   * Prepares the success view.
   *
   * @param outputData the output data
   */
  void prepareSuccessView(ViewResumeOutputData outputData);
}
