package uses.browse;

/**
 * Output boundary of the browse use case, which loads products a block at a time using the user's
 * search and filters. The presenter implements it.
 */
public interface BrowseOutputBoundary {
    void prepareSuccessView(BrowseOutputData data);

    void prepareFailView(String errorMessage);
}
