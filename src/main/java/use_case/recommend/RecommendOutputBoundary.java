package use_case.recommend;

/** Receives the result of a recommendation. */
public interface RecommendOutputBoundary {
  /** Shows the recommended quests, best match first. */
  void prepareSuccessView(RecommendOutputData outputData);

  /** Shows why no recommendations could be made. */
  void prepareFailView(String errorMessage);
}