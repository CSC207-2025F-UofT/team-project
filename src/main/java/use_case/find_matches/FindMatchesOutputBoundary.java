package use_case.find_matches;

public interface FindMatchesOutputBoundary {

    void prepareSuccessView(FindMatchesOutputData outputData);

    void prepareFailView(String errorMessage);

}
