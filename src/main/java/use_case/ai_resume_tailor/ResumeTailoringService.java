package use_case.ai_resume_tailor;

/** Defines the AI analysis service required for resume tailoring. */
public interface ResumeTailoringService {

  /**
   * Analyzes a resume against an internship job description.
   *
   * @param resumeText the extracted text of the selected resume
   * @param jobDescription the internship's job description
   * @return the generated resume analysis
   */
  TailorResumeAnalysis analyze(String resumeText, String jobDescription);
}