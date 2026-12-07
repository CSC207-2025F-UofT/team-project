package use_case.recommendations;

/** Starts the recommendations use case. */
public interface RecommendationsInputBoundary {

  /** Recommends movies based on the user's highly rated movies. */
  void execute();
}
