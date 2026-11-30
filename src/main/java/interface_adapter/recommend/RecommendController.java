package interface_adapter.recommend;

import use_case.recommend.RecommendInputBoundary;
import use_case.recommend.RecommendInputData;

import java.util.List;

/**
 * Called by the questionnaire view when the user submits.
 * Packages the raw selections into input data and hands them to the use case.
 * No validation here: the interactor already does it.
 */
public class RecommendController {

    private final RecommendInputBoundary interactor;

    public RecommendController(RecommendInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(List<String> interests, String activityType,
                        String availableTime, String budget) {
        interactor.execute(
                new RecommendInputData(interests, activityType, availableTime, budget));
    }
}
