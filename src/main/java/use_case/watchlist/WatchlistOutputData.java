package use_case.watchlist;

import java.util.List;

public class WatchlistOutputData {

    public static class Entry {
        private final int movieId;
        private final String title;
        private final int releaseYear;
        private final String director;
        private final String posterURL;
        private final double rating;
        private final String reviewText;
        private final String dateWatched;

        public Entry(int movieId, String title, int releaseYear, String director,
                     String posterURL, double rating, String reviewText, String dateWatched) {
            this.movieId = movieId;
            this.title = title;
            this.releaseYear = releaseYear;
            this.director = director;
            this.posterURL = posterURL;
            this.rating = rating;
            this.reviewText = reviewText;
            this.dateWatched = dateWatched;
        }

        public int getMovieId() {
            return movieId;
        }

        public String getTitle() {
            return title;
        }

        public int getReleaseYear() {
            return releaseYear;
        }

        public String getDirector() {
            return director;
        }

        public String getPosterURL() {
            return posterURL;
        }

        public double getRating() {
            return rating;
        }

        public String getReviewText() {
            return reviewText;
        }

        public String getDateWatched() {
            return dateWatched;
        }
    }

    private final List<Entry> entries;
    private final String message;

    public WatchlistOutputData(List<Entry> entries, String message) {
        this.entries = entries;
        this.message = message;
    }

    public List<Entry> getEntries() {
        return entries;
    }

    public String getMessage() {
        return message;
    }
}
