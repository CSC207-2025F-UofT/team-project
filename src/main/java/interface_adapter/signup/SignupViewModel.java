package interface_adapter.signup;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Stores registration state and notifies the view of changes.
 */
public class SignupViewModel {
    public static final String VIEW_NAME = "signup";

    private final SignupState state = new SignupState();
    private final List<Runnable> listeners = new ArrayList<>();

    /**
     * Returns the registration state.
     *
     * @return the current state
     */
    public SignupState getState() {
        return state;
    }

    /**
     * Registers a view update listener.
     *
     * @param listener the callback to run when state changes
     */
    public void addListener(Runnable listener) {
        listeners.add(Objects.requireNonNull(listener));
    }

    /**
     * Notifies listeners that the state has changed.
     */
    public void notifyStateChanged() {
        for (Runnable listener : new ArrayList<>(listeners)) {
            listener.run();
        }
    }
}