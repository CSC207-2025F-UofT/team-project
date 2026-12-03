package org.example.cocktailcraft.interface_adapter.profile;

import java.util.ArrayList;
import java.util.List;


public class ProfileViewModel {

    private ProfileState state = new ProfileState();

    private final List<ProfileViewModelListener> listeners =
            new ArrayList<>();

    public ProfileState getState() {
        return state;
    }

    public void setState(ProfileState state) {
        this.state = state;
    }

    public void addListener(ProfileViewModelListener listener) {
        listeners.add(listener);
    }


    public void notifyStateChanged() {
        for (ProfileViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

    public void clearState() {
        state = new ProfileState();
        notifyStateChanged();
    }
}
