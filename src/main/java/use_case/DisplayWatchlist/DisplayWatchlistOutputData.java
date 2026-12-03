package use_case.DisplayWatchlist;

import java.util.List;

/**
 * Output data for the Display Watchlist use case.
 */
public class DisplayWatchlistOutputData {

    private final String username;
    private final List<MovieData> movies;

    public DisplayWatchlistOutputData(String username,
                                      List<MovieData> movies) {
        this.username = username;
        this.movies = movies;
    }

    public String getUsername() {
        return username;
    }

    public List<MovieData> getMovies() {
        return movies;
    }

    /**
     * Movie information required by the watchlist view.
     */
    public static class MovieData {

        private final String id;
        private final String title;
        private final String posterUrl;

        public MovieData(String id, String title, String posterUrl) {
            this.id = id;
            this.title = title;
            this.posterUrl = posterUrl;
        }

        public String getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public String getPosterUrl() {
            return posterUrl;
        }
    }
}