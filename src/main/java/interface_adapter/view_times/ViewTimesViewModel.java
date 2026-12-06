package interface_adapter.view_times;

import interface_adapter.login.LoginViewModelListener;

import java.util.ArrayList;
import java.util.List;

public class ViewTimesViewModel {
    public static final String VIEW_NAME = "view times";

    private final List<ViewTimesViewModelListener> listeners = new ArrayList<>();

    private ViewTimesState state = new ViewTimesState();

    public ViewTimesState getState() {
         return state;
    }

    public void setState(ViewTimesState state) {
        this.state = state;}

    public void addListener(ViewTimesViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (ViewTimesViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }




}
