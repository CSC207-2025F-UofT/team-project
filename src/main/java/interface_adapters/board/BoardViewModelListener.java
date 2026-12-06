package interface_adapters.board;

public interface BoardViewModelListener {
    /**
     * Responds to a board state notification by reading the current view model state.
     */
    void gamestateChanged();
}
