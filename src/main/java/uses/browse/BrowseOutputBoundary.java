package uses.browse;

public interface BrowseOutputBoundary {
    void prepareSuccessView(BrowseOutputData data);

    void prepareFailView(String errorMessage);
}
