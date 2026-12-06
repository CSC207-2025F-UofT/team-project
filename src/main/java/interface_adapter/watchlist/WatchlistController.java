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
     * Adds a watched movie review entry to the user's watchlist.
     *
     * @param movieId the TMDB movie identifier
     * @param title the movie title
     * @param releaseYear the release year, or 0 if unknown
     * @param genres the movie's genre names
     * @param director the director's name
     * @param overview the movie synopsis
     * @param posterUrl the full poster image URL
     * @param runtimeMinutes the runtime in minutes
     * @param rating the user's rating between 0.0 and 5.0
     * @param reviewText optional user review text
     * @param dateWatched the date watched in YYYY-MM-DD format
     */
    public void addToWatchlist(
            int movieId,
            String title,
            int releaseYear,
            Collection<String> genres,
            String director,
            String overview,
            String posterUrl,
            int runtimeMinutes,
            double rating,
            String reviewText,
            String dateWatched) {
        final AddToWatchlistInputData inputData = new AddToWatchlistInputData(
                movieId, title, releaseYear, genres, director, overview, posterUrl,
                runtimeMinutes, rating, reviewText, dateWatched);
        watchlistInteractor.addToWatchlist(inputData);
    }

    public void updateReview(int movieID, double newRating, String newReviewText, String newDateWatched) {
        watchlistInteractor.updateReview(movieID, newRating, newReviewText, newDateWatched);
    }

    public void deleteReview(int movieID) {
        watchlistInteractor.deleteReview(movieID);
    }
}
