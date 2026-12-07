package interface_adapter.Favorite;

import use_case.Favorite.FavoriteInputBoundary;
import use_case.Favorite.FavoriteInputData;

/** Receives a request from the view and passes it to the favourite use case. */
public class FavoriteController {
    /** Input boundary for adding a favorite. */
    private final FavoriteInputBoundary inputBoundary;

    /**
     * Connects add requests to the input boundary.
     *
     * @param favoriteUseCase input boundary for adding a favorite
     */
    public FavoriteController(
            final FavoriteInputBoundary favoriteUseCase) {
        if (favoriteUseCase == null) {
            throw new IllegalArgumentException("Favorite use case is required");
        }
        inputBoundary = favoriteUseCase;
    }

    /**
     * Requests that the selected movie be saved for the account.
     *
     * @param username account that owns the favorites
     * @param tmdbMovieId TMDB identifier of the selected movie
     */
    public void addFavorite(final String username, final int tmdbMovieId) {
        addFavorite(username, tmdbMovieId, null);
    }

    /**
     * Adds the movie selected in the search results.
     * @param username current account
     * @param tmdbMovieId selected TMDB ID
     * @param title selected movie title
     */
    public void addFavorite(final String username, final int tmdbMovieId,
                            final String title) {
        inputBoundary.addFavorite(new FavoriteInputData(
                username, tmdbMovieId, title));
    }
}
