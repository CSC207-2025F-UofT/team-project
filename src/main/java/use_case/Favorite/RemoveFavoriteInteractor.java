package use_case.Favorite;

/** Removes a saved ID from the specified account after validating the request. */
public final class RemoveFavoriteInteractor implements RemoveFavoriteInputBoundary {
    private final FavoriteMovieDataAccessInterface favorites;

    /**
     * Uses the supplied storage boundary for removals.
     *
     * @param favorites storage boundary for per-account movie IDs
     */
    public RemoveFavoriteInteractor(FavoriteMovieDataAccessInterface favorites) {
        this.favorites = favorites;
    }

    /** {@inheritDoc} */
    @Override
    public boolean execute(String username, int movieId) {
        if (username == null || username.isBlank() || movieId <= 0) {
            throw new IllegalArgumentException("A username and a positive movie ID are required.");
        }
        return favorites.removeFavorite(username, movieId);
    }
}
