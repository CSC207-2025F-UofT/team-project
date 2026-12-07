package use_case.journal;

public interface SearchLocationOutputBoundary {

    void prepareSuccessView(SearchLocationOutputData outputData);

    void prepareFailView(String errorMessage);
}
