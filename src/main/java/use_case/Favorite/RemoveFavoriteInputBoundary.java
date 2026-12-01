package use_case.Favorite;

public interface RemoveFavoriteInputBoundary {
    /** Returns false when this user's saved entry was already absent. */
    boolean execute(String username, int movieId);
}
