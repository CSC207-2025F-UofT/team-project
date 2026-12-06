package interface_adapter.watchlist;

import java.util.Collection;
import use_case.watchlist.AddToWatchlistInputData;
import use_case.watchlist.WatchlistInputBoundary;

public class WatchlistController {
    private final WatchlistInputBoundary watchlistInteractor;

    public WatchlistController(WatchlistInputBoundary watchlistInteractor) {
        this.watchlistInteractor = watchlistInteractor;
    }

    public void loadWatchlist() {
        watchlistInteractor.loadWatchlist();
    }

    /**
     * Adds a movie to the user's watchlist.
     *
     * @param movieId the TMDB movie identifier
     * @param title the movie title
     * @param releaseYear the release year, or 0 if unknown
     * @param genres the movie's genre names
     * @param director the director's name
     * @param overview the movie synopsis
     * @param posterUrl the full poster image URL
     * @param runtimeMinutes the runtime in minutes
     */
    public void addToWatchlist(
            int movieId,
            String title,
            int releaseYear,
            Collection<String> genres,
            String director,
            String overview,
            String posterUrl,
            int runtimeMinutes) {
        final AddToWatchlistInputData inputData = new AddToWatchlistInputData(
                movieId, title, releaseYear, genres, director, overview, posterUrl, runtimeMinutes);
        watchlistInteractor.addToWatchlist(inputData);
    }

    public void updateReview(int movieID, double newRating, String newReviewText, String newDateWatched) {
        watchlistInteractor.updateReview(movieID, newRating, newReviewText, newDateWatched);
    }

    public void deleteReview(int movieID) {
        watchlistInteractor.deleteReview(movieID);
    }
}
