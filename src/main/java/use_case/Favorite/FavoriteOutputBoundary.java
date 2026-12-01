package use_case.Favorite;

/** Output boundary used by the favourite interactor to present its result. */
public interface FavoriteOutputBoundary {
    /**
     * Reports a successful addition to the view.
     *
     * @param outputData result of a successful addition
     */
    void prepareSuccessView(FavoriteOutputData outputData);

    /**
     * Reports why the requested movie could not be added.
     *
     * @param message feedback to display
     */
    void prepareFailView(String message);
}
