package interface_adapter.DisplayWatchlist;

import java.util.ArrayList;
import java.util.List;

/**
 * What the watchlist page shows: the user and their movies
 * (title and poster).
 */
public final class WatchlistState {

    /** The username of the current user. */
    private String username = "";

    /** The movies displayed on the watchlist page. */
    private List<Item> items = new ArrayList<>();

    /** The current error message. */
    private String errorMessage = "";

    /**
     * Returns the username.
     *
     * @return the current username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Updates the username.
     *
     * @param newUsername the new username
     */
    public void setUsername(final String newUsername) {
        this.username = newUsername;
    }

    /**
     * Returns the watchlist items.
     *
     * @return the list of watchlist items
     */
    public List<Item> getItems() {
        return items;
    }

    /**
     * Updates the watchlist items.
     *
     * @param newItems the new list of items
     */
    public void setItems(final List<Item> newItems) {
        this.items = newItems;
    }

    /**
     * Returns the error message.
     *
     * @return the current error message
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Updates the error message.
     *
     * @param newErrorMessage the new error message
     */
    public void setErrorMessage(final String newErrorMessage) {
        this.errorMessage = newErrorMessage;
    }

    /**
     * Adds a movie to the page if it is not shown yet.
     *
     * @param item the movie to show
     */
    public void addItem(final Item item) {
        for (Item existing : items) {
            if (existing.getMovieId().equals(item.getMovieId())) {
                return;
            }
        }
        items.add(item);
    }

    /**
     * One movie card on the watchlist page.
     */
    public static final class Item {

        /** The movie ID. */
        private final String movieId;

        /** The movie title. */
        private final String title;

        /** The movie poster URL. */
        private final String posterUrl;

        /**
         * Creates a watchlist item.
         *
         * @param id the movie ID
         * @param movieTitle the movie title
         * @param moviePosterUrl the movie poster URL
         */
        public Item(final String id,
                    final String movieTitle,
                    final String moviePosterUrl) {
            this.movieId = id;
            this.title = movieTitle;
            this.posterUrl = moviePosterUrl;
        }

        /**
         * Returns the movie ID.
         *
         * @return the movie ID
         */
        public String getMovieId() {
            return movieId;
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
