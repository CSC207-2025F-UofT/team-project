package use_case.browse;

public interface BrowseOutputBoundary {

    void prepareList(BrowseOutputData outputData);

    void prepareFailView(String errorMessage);
}