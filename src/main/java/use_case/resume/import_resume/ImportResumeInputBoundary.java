package use_case.resume.import_resume;

/**
 * Input boundary for the Import Resume use case.
 */
public interface ImportResumeInputBoundary {

  /**
   * Executes the Import Resume use case.
   *
   * @param inputData the input data for this use case
   */
  void execute(ImportResumeInputData inputData);
}
