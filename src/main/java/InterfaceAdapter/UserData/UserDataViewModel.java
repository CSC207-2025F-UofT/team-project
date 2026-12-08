package InterfaceAdapter.UserData;

import InterfaceAdapter.State;
import InterfaceAdapter.ViewModel;
import InterfaceAdapter.ViewModelListener;

import java.util.ArrayList;
import java.util.List;

public class UserDataViewModel implements ViewModel {
    public static final String VIEW_NAME = "user_data";

    private final List<ViewModelListener> listeners = new ArrayList<>();
    private UserDataState state = new UserDataState();

    public UserDataState getState() {
        return state;
    }

    @Override
    public void setState(State state) {
        this.state = (UserDataState) state;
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
