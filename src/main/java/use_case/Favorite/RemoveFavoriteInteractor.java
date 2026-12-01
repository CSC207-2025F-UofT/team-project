package use_case.Favorite;

public final class RemoveFavoriteInteractor implements RemoveFavoriteInputBoundary {
    private final FavoriteMovieDataAccessInterface favorites;

    public RemoveFavoriteInteractor(FavoriteMovieDataAccessInterface favorites) {
        this.favorites = favorites;
    }

    @Override
    public boolean execute(String username, int movieId) {
        if (username == null || username.isBlank() || movieId <= 0) {
            throw new IllegalArgumentException("A username and a positive movie ID are required.");
        }
        return favorites.removeFavorite(username, movieId);
    }
}
