package use_case.find_path;

// The Output Boundary for the Find Path Use Case.
public interface FindPathOutputBoundary {

    // Presents the path (empty when there is no start and finish yet) with its length and estimated time.
    void prepareSuccessView(FindPathOutputData outputData);

    // Presents why no path could be found.
    void prepareFailView(String errorMessage);
}
