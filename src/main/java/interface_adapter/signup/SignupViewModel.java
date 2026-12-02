package interface_adapter.signup;

import java.util.ArrayList;
import java.util.List;

public class SignupViewModel {
    public static final String VIEW_NAME = "signup";

    private final List<SignupViewModelListener> listeners = new ArrayList<>();

    private SignupState state = new SignupState();

    public SignupState getState() {
        return state;
    }

    public void setState(SignupState state) {
        this.state = state;
    }

    public void addListener(SignupViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (SignupViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

}
