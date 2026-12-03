package org.example.cocktailcraft.interface_adapter.logout;

import java.util.ArrayList;
import java.util.List;

public class LogoutViewModel {

    private final List<LogoutViewModelListener> listeners =
            new ArrayList<>();

    private LogoutState state = new LogoutState();

    public LogoutState getState() {
        return state;
    }

    public void setState(LogoutState state) {
        this.state = state;
    }

    public void addListener(LogoutViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (LogoutViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
