package use_case.search_paper;

public interface SearchPaperOutputBoundary {
    void prepareSuccessView(SearchPaperOutputData outputData);

    void prepareFailView(String errorMessage);
}
