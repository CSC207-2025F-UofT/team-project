package use_case.Favorite;

/** Input boundary for the add-to-favourites use case. */
public interface FavoriteInputBoundary {
    /**
     * Requests that the selected movie be saved for the account.
     *
     * @param inputData account and movie selection
     */
    void addFavorite(FavoriteInputData inputData);
}
