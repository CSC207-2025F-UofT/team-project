package interface_adapter.recommendations;

import use_case.recommendations.RecommendationsInputBoundary;

/** Passes the "Get recommendations" request from the view to the use case. */
public class RecommendationsController {
  private final RecommendationsInputBoundary recommendationsInteractor;

  /**
   * Creates the controller.
   *
   * @param recommendationsInteractor the use case to run
   */
  public RecommendationsController(RecommendationsInputBoundary recommendationsInteractor) {
    this.recommendationsInteractor = recommendationsInteractor;
  }

  /** Asks the use case for recommendations. */
  public void execute() {
    recommendationsInteractor.execute();
  }
}
