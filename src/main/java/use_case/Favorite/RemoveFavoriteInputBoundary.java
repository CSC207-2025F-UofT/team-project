package use_case.Favorite;

/** Accepts requests to remove a movie from one account. */
public interface RemoveFavoriteInputBoundary {
    /**
     * Removes one saved movie from this account.
     *
     * @param username account that owns the favorites
     * @param movieId TMDB identifier of the selected movie
     * @return true if the saved entry existed
     * @throws IllegalArgumentException if the username is blank or missing, or the ID is not positive
     */
    boolean execute(String username, int movieId);
}
