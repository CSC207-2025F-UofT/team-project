package interface_adapters.load.game_list;

/**
 * Listener interface for observing changes to the games list View Model
 */
public interface GamesListViewModelListener {
    /**
     * Called when games list state has changed
     */
    public void gameListChanged();
}
