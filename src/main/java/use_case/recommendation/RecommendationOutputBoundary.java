package use_case.recommendation;

/** Publishes recommendation previews, final results or a retrieval/profile failure. */
public interface RecommendationOutputBoundary {
  /** Presents a preview during retrieval or the final ranked suggestions and warnings. */
  void presentResults(RecommendationOutputData data);

  /** Presents a reason why recommendations are unavailable. */
  void presentError(String message);
}
