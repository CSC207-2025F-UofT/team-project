package use_case.DisplayWatchlist;

import java.util.List;

/**
 * Output data for the Display Watchlist use case.
 */
public final class DisplayWatchlistOutputData {

    /** The username of the current user. */
    private final String username;

    /** The movies in the user's watchlist. */
    private final List<MovieData> movies;

    /**
     * Creates the output data for displaying the watchlist.
     *
     * @param user the username
     * @param movieList the list of movies
     */
    public DisplayWatchlistOutputData(final String user,
                                      final List<MovieData> movieList) {
        this.username = user;
        this.movies = movieList;
    }

    /**
     * Returns the username.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the movies in the watchlist.
     *
     * @return the list of movies
     */
    public List<MovieData> getMovies() {
        return movies;
    }

    /**
     * Movie information required by the watchlist view.
     */
    public static final class MovieData {

        /** The ID of the movie. */
        private final String id;

        /** The title of the movie. */
        private final String title;

        /** The poster URL of the movie. */
        private final String posterUrl;

        /**
         * Creates the movie data for the watchlist.
         *
         * @param movieId the movie ID
         * @param movieTitle the movie title
         * @param moviePosterUrl the movie poster URL
         */
        public MovieData(final String movieId,
                         final String movieTitle,
                         final String moviePosterUrl) {
            this.id = movieId;
            this.title = movieTitle;
            this.posterUrl = moviePosterUrl;
        }

        /**
         * Returns the movie ID.
         *
         * @return the movie ID
         */
        public String getId() {
            return id;
        }

        /**
         * Returns the movie title.
         *
         * @return the movie title
         */
        public String getTitle() {
            return title;
        }

        /**
         * Returns the movie poster URL.
         *
         * @return the movie poster URL
         */
        public String getPosterUrl() {
            return posterUrl;
        }
    }
}
