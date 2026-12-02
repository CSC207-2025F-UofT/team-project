package interface_adapter.view_saved_papers;

import java.util.ArrayList;
import java.util.List;

public class ViewSavedPapersViewModel {
    public static final String VIEW_NAME = "My Library";
    private final List<ViewSavedPapersViewModelListener> listeners = new ArrayList<>();
    private ViewSavedPapersState state = new ViewSavedPapersState();

    public ViewSavedPapersState getState() {
        return state;
    }

    public void setState(ViewSavedPapersState state) {
        this.state = state;
    }

    public void addListener(ViewSavedPapersViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (ViewSavedPapersViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
