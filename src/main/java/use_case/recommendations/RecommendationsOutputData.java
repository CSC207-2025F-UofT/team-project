package use_case.recommendations;

import java.util.List;

/** The ranked recommendations, best first. */
public class RecommendationsOutputData {
  private final List<RecommendedMovie> recommendations;

  /**
   * Creates the output data.
   *
   * @param recommendations the recommendations, best first
   */
  public RecommendationsOutputData(List<RecommendedMovie> recommendations) {
    this.recommendations = recommendations;
  }

  /**
   * Returns the recommendations.
   *
   * @return the recommendations, best first
   */
  public List<RecommendedMovie> getRecommendations() {
    return recommendations;
  }
}
