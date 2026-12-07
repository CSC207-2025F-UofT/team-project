package use_case.recommendation;

/** UC7 entry point. All criteria come from the saved profile. */
@FunctionalInterface
public interface RecommendationInputBoundary {
  /** Reuses available postings unless the student explicitly requests a new search. */
  void execute(boolean refreshPostings);
}
