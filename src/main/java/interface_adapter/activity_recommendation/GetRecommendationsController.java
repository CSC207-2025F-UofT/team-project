package interface_adapter.activity_recommendation;

import use_case.activity_recommendation.GetRecommendationsInputBoundary;
import use_case.activity_recommendation.GetRecommendationsInputData;

public class GetRecommendationsController {

    private final GetRecommendationsInputBoundary interactor;

    public GetRecommendationsController(
            GetRecommendationsInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String userId, String tripId) {
        execute(userId, tripId, "popular attractions");
    }

    public void execute(
            String userId, String tripId, String searchTerm) {

        interactor.execute(
                new GetRecommendationsInputData(
                        userId, tripId, searchTerm));
    }
}
