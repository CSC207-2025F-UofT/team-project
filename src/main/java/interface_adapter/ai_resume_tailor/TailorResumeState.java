package interface_adapter.ai_resume_tailor;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Immutable presentation state for AI resume tailoring. */
public final class TailorResumeState {

  private final Result result;
  private final String message;
  private final boolean loading;
  private final boolean error;

  /** Constructs a presentation state with an optional analysis result. */
  public TailorResumeState(
      Result result, String message, boolean loading, boolean error) {
    this.result = result;
    this.message = Objects.requireNonNull(message);
    this.loading = loading;
    this.error = error;
  }

  public Optional<Result> getResult() {
    return Optional.ofNullable(result);
  }

  public String getMessage() {
    return message;
  }

  public boolean isLoading() {
    return loading;
  }

  public boolean isError() {
    return error;
  }

  /** Display data for a completed resume analysis. */
  public static final class Result {

    private final String postingTitle;
    private final String resumeName;
    private final List<String> matchedSkills;
    private final List<String> missingSkills;
    private final List<Suggestion> suggestions;

    /** Creates an immutable analysis result for display. */
    public Result(
        String postingTitle,
        String resumeName,
        List<String> matchedSkills,
        List<String> missingSkills,
        List<Suggestion> suggestions) {
      this.postingTitle = Objects.requireNonNull(postingTitle);
      this.resumeName = Objects.requireNonNull(resumeName);
      this.matchedSkills = List.copyOf(matchedSkills);
      this.missingSkills = List.copyOf(missingSkills);
      this.suggestions = List.copyOf(suggestions);
    }

    public String getPostingTitle() {
      return postingTitle;
    }

    public String getResumeName() {
      return resumeName;
    }

    public List<String> getMatchedSkills() {
      return matchedSkills;
    }

    public List<String> getMissingSkills() {
      return missingSkills;
    }

    public List<Suggestion> getSuggestions() {
      return suggestions;
    }
  }

  /** Display information for one suggested resume improvement. */
  public static final class Suggestion {

    private final String originalText;
    private final String suggestedText;
    private final String explanation;

    /** Constructs a display suggestion. */
    public Suggestion(
        String originalText, String suggestedText, String explanation) {
      this.originalText = Objects.requireNonNull(originalText);
      this.suggestedText = Objects.requireNonNull(suggestedText);
      this.explanation = Objects.requireNonNull(explanation);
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
}