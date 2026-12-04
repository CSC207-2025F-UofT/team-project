package interface_adapter.make_new_player;

import java.util.ArrayList;
import java.util.List;

/**
 * View model for the New player view
 */
public class NewPlayerViewModel {
    public static final String TITLE_LABEL = "Welcome to Birdle!";
    public static final String USERNAME_LABEL = "Username:";

    public static final String NEXT_BUTTON_LABEL = "Next";

    private final List<NewPlayerViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "enter username";

    private NewPlayerState state = new NewPlayerState();

    public NewPlayerState getState() {
        return this.state;
    }

    public void setState(NewPlayerState state) {
        this.state = state;
    }

    public void addListener(NewPlayerViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (NewPlayerViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
