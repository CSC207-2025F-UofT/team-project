package use_case.ai_resume_tailor;

/** Represents an AI-generated suggestion for improving a resume. */
public final class TailorResumeSuggestion {

  private final String originalText;
  private final String suggestedText;
  private final String explanation;

  /**
   * Creates a suggestion for improving a resume.
   *
   * @param originalText the text from the original resume
   * @param suggestedText the AI-generated replacement
   * @param explanation why the change is recommended
   */
  public TailorResumeSuggestion(
      String originalText, String suggestedText, String explanation) {
    this.originalText = originalText;
    this.suggestedText = suggestedText;
    this.explanation = explanation;
  }

  public String getOriginalText() {
    return originalText;
  }

  public String getSuggestedText() {
    return suggestedText;
  }

  public String getExplanation() {
    return explanation;
  }
}