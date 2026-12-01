package use_case.Favorite;

/** Supplies the saved movies in display order as each lookup completes. */
public interface ViewFavoritesInputBoundary {
    interface Output {
        void movieLoaded(int movieId, String title, String posterUrl);
    }

    void execute(String username, Output output);
}
