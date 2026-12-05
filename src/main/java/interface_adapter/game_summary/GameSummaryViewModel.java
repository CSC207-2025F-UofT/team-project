package interface_adapter.game_summary;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the Game Summary View.
 */
public class GameSummaryViewModel {
    private final List<GameSummaryViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "game summary";

    private GameSummaryState state = new GameSummaryState();

    /**
     * Gets the current summary state.
     * @return the current GameSummaryState
     */
    public GameSummaryState getState() {
        return state;
    }

    /**
     * Replaces the summary state.
     * @param state the new GameSummaryState
     */
    public void setState(GameSummaryState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be told when the state changes.
     * @param listener the listener to add (usually the GameSummaryView)
     */
    public void addListener(GameSummaryViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Tells every listener that the state has changed so they can redraw.
     */
    public void notifyStateChanged() {
        for (GameSummaryViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
