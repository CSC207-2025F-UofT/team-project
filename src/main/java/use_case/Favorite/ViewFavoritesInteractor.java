package use_case.Favorite;

import entities.Movie;

/** Reads saved IDs in order and looks up the movie details for each ID. */
public final class ViewFavoritesInteractor implements ViewFavoritesInputBoundary {
    private final FavoriteMovieDataAccessInterface favorites;
    private final FavoriteMovieLookup movies;

    /**
     * Combines stored IDs with movie details for the gallery.
     *
     * @param favorites storage boundary for per-account movie IDs
     * @param movies lookup for individual movie details
     */
    public ViewFavoritesInteractor(FavoriteMovieDataAccessInterface favorites, FavoriteMovieLookup movies) {
        this.favorites = favorites;
        this.movies = movies;
    }

    /** {@inheritDoc} */
    @Override
    public void execute(String username, Output output) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Please sign in to view your favorites.");
        }
        for (int id : favorites.getFavoriteMovieIds(username)) {
            if (Thread.currentThread().isInterrupted()) {
                return;
            }
            Movie movie = movies.getMovieById(id);
            if (movie == null) {
                output.movieLoaded(id, null, null);
            } else {
                output.movieLoaded(id, movie.getName(), movie.getPosterPath());
            }
        }
    }
}
