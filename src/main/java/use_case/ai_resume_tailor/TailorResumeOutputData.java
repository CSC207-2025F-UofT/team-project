package use_case.ai_resume_tailor;

import java.util.Objects;

/** Output data for a successful AI resume analysis. */
public final class TailorResumeOutputData {

  private final String postingTitle;
  private final String resumeName;
  private final TailorResumeAnalysis analysis;

  /**
   * Constructs the output data for a completed resume analysis.
   *
   * @param postingTitle the title of the shortlisted internship
   * @param resumeName the name of the selected resume
   * @param analysis the AI-generated analysis
   */
  public TailorResumeOutputData(
      String postingTitle, String resumeName, TailorResumeAnalysis analysis) {
    this.postingTitle = Objects.requireNonNull(postingTitle);
    this.resumeName = Objects.requireNonNull(resumeName);
    this.analysis = Objects.requireNonNull(analysis);
  }

  public String getPostingTitle() {
    return postingTitle;
  }

  public String getResumeName() {
    return resumeName;
  }

  public TailorResumeAnalysis getAnalysis() {
    return analysis;
  }
}
