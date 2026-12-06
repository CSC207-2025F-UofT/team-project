package use_case.recommend;

/** Entry point of the Recommend use case. */
public interface RecommendInputBoundary {
  /** Ranks quests for the given answers; the result goes to the output boundary. */
  void execute(RecommendInputData inputData);
}