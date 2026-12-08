package InterfaceAdapter.ViewUserData;

import InterfaceAdapter.State;
import InterfaceAdapter.ViewModelListener;
import InterfaceAdapter.ViewModel;
import java.util.ArrayList;
import java.util.List;

public class ViewUserDataViewModel implements ViewModel {
    private final List<ViewModelListener> listeners = new ArrayList<>();
    private ViewUserDataState state = new ViewUserDataState();

    public ViewUserDataState getState() {
        return state;
    }

    @Override
    public void setState(State state) {
        if (!(state instanceof ViewUserDataState)) {
            throw new IllegalArgumentException("ViewUserDataViewModel requires ViewUserDataState.");
        }
        this.state = (ViewUserDataState) state;
    }

    @Override
    public void addListener(ViewModelListener listener) {
        listeners.add(listener);
    }

    @Override
    public void notifyStateChanged() {
        for (ViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

}
