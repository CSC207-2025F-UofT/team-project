package interface_adapters.player_cards;

import java.awt.*;
import java.util.ArrayList;

public class PlayerCardsViewModel {
    private final ArrayList<PlayerCardsViewModelListener> listeners = new ArrayList<>();

    private final PlayerCardsState state;

    /**
     * Creates the view model with placeholder cards shown before any game is loaded.
     */
    public PlayerCardsViewModel() {
        state = new PlayerCardsState(
                "",
                "",
                "No game loaded",
                "No game loaded",
                0,
                0,
                60,
                new Color(72, 80, 84),
                new Font("SansSerif", Font.BOLD, 13),
                new Color(180, 185, 190)
        );
    }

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
