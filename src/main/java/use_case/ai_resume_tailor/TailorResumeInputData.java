package use_case.ai_resume_tailor;

/** Input data for analyzing a resume against a shortlisted internship. */
public final class TailorResumeInputData {

  private final String userId;
  private final String postingId;
  private final String resumeId;

  /**
   * Constructs the input data for the AI resume tailoring use case.
   *
   * @param userId the ID of the current user
   * @param postingId the stable ID of the shortlisted internship
   * @param resumeId the ID of the selected resume
   */
  public TailorResumeInputData(
      String userId, String postingId, String resumeId) {
    this.userId = userId;
    this.postingId = postingId;
    this.resumeId = resumeId;
  }

  public String getUserId() {
    return userId;
  }

  public String getPostingId() {
    return postingId;
  }

  public String getResumeId() {
    return resumeId;
  }
}