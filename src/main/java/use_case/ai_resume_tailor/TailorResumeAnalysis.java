package use_case.ai_resume_tailor;

import java.util.List;

/** Represents the complete result of an AI resume analysis. */
public final class TailorResumeAnalysis {

  private final List<String> matchedSkills;
  private final List<String> missingSkills;
  private final List<TailorResumeSuggestion> suggestions;

  /**
   * Constructs an AI resume analysis result.
   *
   * @param matchedSkills skills demonstrated in the resume
   * @param missingSkills job requirements not demonstrated in the resume
   * @param suggestions suggested improvements to the resume
   */
  public TailorResumeAnalysis(
      List<String> matchedSkills,
      List<String> missingSkills,
      List<TailorResumeSuggestion> suggestions) {
    this.matchedSkills = List.copyOf(matchedSkills);
    this.missingSkills = List.copyOf(missingSkills);
    this.suggestions = List.copyOf(suggestions);
  }

  public List<String> getMatchedSkills() {
    return matchedSkills;
  }

  public List<String> getMissingSkills() {
    return missingSkills;
  }

  public List<TailorResumeSuggestion> getSuggestions() {
    return suggestions;
  }
}