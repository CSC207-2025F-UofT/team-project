package use_case.Favorite;

/** Supplies the saved movies in display order as each lookup completes. */
public interface ViewFavoritesInputBoundary {
    /** Receives one result per saved ID, including movies whose metadata is unavailable. */
    interface Output {
        /**
         * Delivers one saved ID and the metadata available for it.
         *
         * @param movieId TMDB identifier of the selected movie
         * @param title movie title, or null when unavailable
         * @param posterUrl poster image URL, or null when unavailable
         */
        void movieLoaded(int movieId, String title, String posterUrl);
    }

    /**
     * Delivers each saved movie in storage order.
     *
     * @param username account that owns the favorites
     * @param output recipient of each movie lookup result
     * @throws IllegalArgumentException if the username is blank or missing
     */
    void execute(String username, Output output);
}
