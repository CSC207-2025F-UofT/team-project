package use_case.ai_resume_tailor;

/** Output boundary for the AI resume tailoring use case. */
public interface TailorResumeOutputBoundary {

  /**
   * Presents the results of a successful resume analysis.
   *
   * @param outputData the completed analysis results
   */
  void prepareSuccessView(TailorResumeOutputData outputData);

  /**
   * Presents an error when resume analysis cannot be completed.
   *
   * @param errorMessage a description of the failure
   */
  void prepareFailView(String errorMessage);
}