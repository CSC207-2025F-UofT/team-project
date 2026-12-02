package interface_adapter.Favorite;

import use_case.Favorite.FavoriteInputBoundary;
import use_case.Favorite.FavoriteInputData;

/** Receives a request from the view and passes it to the favourite use case. */
public class FavoriteController {
    private final FavoriteInputBoundary favoriteUseCase;

    /**
     * Connects add requests to the input boundary.
     *
     * @param favoriteUseCase input boundary for adding a favorite
     */
    public FavoriteController(FavoriteInputBoundary favoriteUseCase) {
        if (favoriteUseCase == null) {
            throw new IllegalArgumentException("Favorite use case is required");
        }
        this.favoriteUseCase = favoriteUseCase;
    }

    /**
     * Requests that the selected movie be saved for the account.
     *
     * @param username account that owns the favorites
     * @param tmdbMovieId TMDB identifier of the selected movie
     */
    public void addFavorite(String username, int tmdbMovieId) {
        favoriteUseCase.addFavorite(new FavoriteInputData(username, tmdbMovieId));
    }
}
