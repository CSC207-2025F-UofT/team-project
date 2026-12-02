package interface_adapter.Favorite;

/** A view implements this interface to react to favourite state changes. */
public interface FavoriteViewModelListener {
    /**
     * Receives the newly published add-to-favorites state.
     *
     * @param state latest result of an add request
     */
    void onFavoriteStateChanged(FavoriteState state);
}
