package use_case.search_for_image;

public interface SearchForImageOutputBoundary {

    void prepareSuccessView(SearchForImageOutputData outputData);

    void prepareFailView(String errorMessage);
}
