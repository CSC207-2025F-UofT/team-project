package use_case.ai_resume_tailor;

/** Input boundary for the AI resume tailoring use case. */
public interface TailorResumeInputBoundary {

  /**
   * Analyzes a selected resume against a shortlisted internship.
   *
   * @param inputData identifies the user, posting, and resume
   */
  void execute(TailorResumeInputData inputData);
}