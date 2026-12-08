package interface_adapter.signup;

import java.util.ArrayList;
import java.util.List;

public class SignupViewModel {
    public static final String VIEW_NAME = "sign up";

    private SignupState state = new SignupState();
    private final List<SignupViewModelListener> listeners = new ArrayList<>();

    public SignupState getState() {
        return state;
    }

    public void setState(SignupState state) {
        this.state = state;
    }

    public void addListener(SignupViewModelListener listener) {
        listeners.add(listener);
    }

    public void fireStateChanged() {
        for (SignupViewModelListener l : listeners) {
            l.signupStateChanged(state);
        }
    }
}