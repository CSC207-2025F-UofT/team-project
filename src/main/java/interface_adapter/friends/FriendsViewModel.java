package interface_adapter.friends;

import java.util.ArrayList;
import java.util.List;

public class FriendsViewModel {
    public static final String VIEW_NAME = "friends";

    private FriendsState state = new FriendsState();
    private final List<FriendsViewModelListener> listeners = new ArrayList<>();

    public FriendsState getState() {
        return state;
    }

    public void setState(FriendsState state) {
        this.state = state;
    }

    public void addListener(FriendsViewModelListener listener) {
        listeners.add(listener);
    }

    public void fireStateChanged() {
        for (FriendsViewModelListener listener : listeners) {
            listener.friendsStateChanged(state);
        }
    }
}