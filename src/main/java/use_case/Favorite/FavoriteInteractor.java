package use_case.Favorite;

import entities.Movie;

/** Implements the application rules for adding a movie to favourites. */
public class FavoriteInteractor implements FavoriteInputBoundary {
    /** Gateway to saved movie IDs. */
    private final FavoriteMovieDataAccessInterface favoriteDataAccessObject;
    /** Receives the result of each request. */
    private final FavoriteOutputBoundary presenter;

    /**
     * Connects the add rules to persistent storage and the output boundary.
     *
     * @param store gateway for reading and writing saved IDs
     * @param output adapter that receives use-case results
     */
    public FavoriteInteractor(final FavoriteMovieDataAccessInterface store,
            final FavoriteOutputBoundary output) {
        if (store == null || output == null) {
            throw new IllegalArgumentException("DAO and output are required");
        }
        this.favoriteDataAccessObject = store;
        this.presenter = output;
    }

    /** {@inheritDoc} */
    @Override
    public void addFavorite(final FavoriteInputData inputData) {
        if (inputData == null) {
            presenter.prepareFailView("No movie was selected.");
            return;
        }

        String username = inputData.getUsername();
        int tmdbMovieId = inputData.getTmdbMovieId();
        if (username == null || username.trim().isEmpty()) {
            presenter.prepareFailView(
                    "Please sign in before adding a favourite.");
            return;
        }
        if (tmdbMovieId <= 0) {
            presenter.prepareFailView(
                    "The selected movie has an invalid TMDB id.");
            return;
        }

        String title = inputData.getTitle();
        if (title == null || title.isBlank()) {
            title = "Movie #" + tmdbMovieId;
        }
        Movie movie = new Movie(title, "", "", tmdbMovieId, "");
        try {
            boolean added = favoriteDataAccessObject.addFavorite(
                    username, movie.getMovieID());
            if (!added) {
                presenter.prepareFailView(
                        "This movie is already in your favourites.");
                return;
            }
        } catch (RuntimeException exception) {
            presenter.prepareFailView(
                    "Could not save this favourite. Please try again.");
            return;
        }

        presenter.prepareSuccessView(new FavoriteOutputData(
                username, movie.getMovieID(), "Added to your favourites."));
    }
}
