package use_case.watchlist;

public interface WatchlistInputBoundary {
    void loadWatchlist();

    /**
     * Adds a movie to the user's watchlist.
     *
     * @param inputData movie metadata to save to the watchlist
     */
    void addToWatchlist(AddToWatchlistInputData inputData);

    void updateReview(int movieID, double newRating, String newReviewText, String newDateWatched);
    void deleteReview(int movieID);
}
