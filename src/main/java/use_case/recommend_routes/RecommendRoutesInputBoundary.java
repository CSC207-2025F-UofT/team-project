package use_case.recommend_routes;

// The Input Boundary for the Recommend Routes Use Case.
public interface RecommendRoutesInputBoundary {

    // Finds routes to recommend to the user with this username.
    void execute(String username);
}
