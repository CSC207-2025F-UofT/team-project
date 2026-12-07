package use_case.recommend_routes;

// The Output Boundary for the Recommend Routes Use Case.
public interface RecommendRoutesOutputBoundary {

    void prepareSuccessView(RecommendRoutesOutputData outputData);

    void prepareFailView(String errorMessage);
}
