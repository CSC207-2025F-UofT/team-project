package interface_adapters.player_cards;

import java.awt.*;
import java.util.ArrayList;

public class PlayerCardsViewModel {
    private final ArrayList<PlayerCardsViewModelListener> listeners = new ArrayList<>();

    private final PlayerCardsState state = new PlayerCardsState();

    public void addListener(PlayerCardsViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Returns the current player card state.
     * @return the current state
     */
    public PlayerCardsState getState() {
        return this.state;
    }

    /**
     * Replaces the current values with those of the given state.
     * @param state the state to copy the new values from
     */
    public void setState(PlayerCardsState state) {
        this.state.setState(state);
    }

    /**
     * Tells every listener that the player card state has changed.
     * Thus, the GUI can redraw the cards.
     */
    public void notifyStateChanged() {
        for (PlayerCardsViewModelListener listener : listeners) {
            listener.playerCardsChanged();
        }
    }
}
