package use_case.browse;

public interface BrowseOutputBoundary {

    void prepareList(BrowseOutputData outputData);

    void prepareFailView(String errorMessage);

    /**
     * Reports a failed deletion without discarding
     * the currently displayed data.
     *
     * @param errorMessage description of the failure
     */
    void prepareClearFailView(String errorMessage);
}