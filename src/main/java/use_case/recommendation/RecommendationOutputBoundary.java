package use_case.recommendation;

/** Publishes recommendation previews, final results or a retrieval/profile failure. */
public interface RecommendationOutputBoundary {
  /** Presents a preview during retrieval or the final ranked suggestions and warnings. */
  void presentResults(RecommendationOutputData data);

  /** Updates progress or reports failure while the last successful results remain usable. */
  default void presentRefresh(int checked, int total, boolean failed) {
    // Consumers that only need postings can keep their last successful list.
  }

  /** Presents a reason why recommendations are unavailable. */
  void presentError(String message);
}
