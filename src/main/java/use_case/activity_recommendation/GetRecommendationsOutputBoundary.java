package use_case.activity_recommendation;

public interface GetRecommendationsOutputBoundary {

    void prepareSuccessView(
            GetRecommendationsOutputData outputData);

    void prepareFailView(String error);
}
