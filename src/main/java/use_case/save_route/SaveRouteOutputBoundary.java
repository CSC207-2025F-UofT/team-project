package use_case.save_route;

// The Output Boundary for the Save Route Use Case.
public interface SaveRouteOutputBoundary {

    void prepareSuccessView(SaveRouteOutputData outputData);

    void prepareFailView(String errorMessage);
}
