package interface_adapter.recommend;

import java.util.List;
import use_case.recommend.RecommendInputBoundary;
import use_case.recommend.RecommendInputData;

/**
 * Called by the questionnaire view when the user submits.
 * Packages the raw selections into input data and hands them to the use case.
 * No validation here: the interactor already does it.
 */
public class RecommendController {

  private final RecommendInputBoundary interactor;

  /** Creates a controller that forwards questionnaire answers to the given use case. */
  public RecommendController(RecommendInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Asks the Recommend use case for quests that match the questionnaire answers. */
  public void execute(List<String> interests, String activityType,
      String availableTime, String budget) {
    interactor.execute(
        new RecommendInputData(interests, activityType, availableTime, budget));
  }
}
