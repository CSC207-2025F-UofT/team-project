package use_case.resume.delete_resume;

/**
 * Input boundary for the Delete Resume use case.
 */
public interface DeleteResumeInputBoundary {

  /**
   * Executes the Delete Resume use case.
   *
   * @param inputData the input data for this use case
   */
  void execute(DeleteResumeInputData inputData);
}
