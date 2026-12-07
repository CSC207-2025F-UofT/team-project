package use_case.recommendations;

/** Receives the result of the recommendations use case. */
public interface RecommendationsOutputBoundary {

  /**
   * Shows the ranked recommendations.
   *
   * @param outputData the recommendations, best first
   */
  void prepareSuccessView(RecommendationsOutputData outputData);

  /**
   * Shows why no recommendations could be made.
   *
   * @param errorMessage the message to show the user
   */
  void prepareFailView(String errorMessage);
}
