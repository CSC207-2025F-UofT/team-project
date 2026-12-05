package use_case.resume.create_resume;

/**
 * Input boundary for the Create Resume use case.
 */
public interface CreateResumeInputBoundary {

  /**
   * Execute the Create Resume Use Case.
   *
   * @param createResumeInputData the input data for this use case
   */
  void execute(CreateResumeInputData createResumeInputData);
}