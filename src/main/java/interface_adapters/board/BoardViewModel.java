package interface_adapters.board;

import java.util.ArrayList;

public class BoardViewModel {
    private final ArrayList<BoardViewModelListener> listeners = new ArrayList<>();

    private BoardGameState state = new BoardGameState();

    /**
     * Registers a listener for future board state notifications.
     *
     * @param listener listener to notify
     */
    public void addListener(BoardViewModelListener listener) {
        listeners.add(listener);
    }

    public BoardGameState getState() {
        return this.state;
    }

    public void setState(BoardGameState state) {
        this.state = state;
    }

    /**
     * Calls registered listeners synchronously in registration order.
     * Listeners can read the current state from this view model.
     */
    public void notifyStateChanged() {
        for (BoardViewModelListener listener : listeners) {
            listener.gamestateChanged();
        }
    }
}
