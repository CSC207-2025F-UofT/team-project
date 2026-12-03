package org.example.cocktailcraft.interface_adapter.signup;

import java.util.ArrayList;
import java.util.List;

public class SignupViewModel {

    private final List<SignupViewModelListener> listeners =
            new ArrayList<>();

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
