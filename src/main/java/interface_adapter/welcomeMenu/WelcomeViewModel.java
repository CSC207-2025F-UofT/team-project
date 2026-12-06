package interface_adapter.welcomeMenu;

import java.util.ArrayList;
import java.util.List;

/**
 * The view model for the Welcome view.
 */
public class WelcomeViewModel {
    private final List<WelcomeViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "welcome";
    public static final String GREETING_LABEL = "Hello, ";
    public static final String PUNCTUATION_LABEL = "!";

    private WelcomeState state = new WelcomeState();

    public WelcomeState getState() {
        return this.state;
    }

    public void setState(WelcomeState state) {
        this.state = state;
    }

    public void addListener(WelcomeViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (WelcomeViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
