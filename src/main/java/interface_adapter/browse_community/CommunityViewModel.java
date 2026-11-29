package interface_adapter.browse_community;

import java.util.ArrayList;
import java.util.List;

public class CommunityViewModel {
    public static final String VIEW_NAME = "community";

    private final List<CommunityViewModelListener> listeners = new ArrayList<>();

    private CommunityState state = new CommunityState();

    public CommunityState getState() {
        return this.state;
    }
    public void setState(CommunityState state) {
        this.state = state;
    }

    public void addListener(CommunityViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (CommunityViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
