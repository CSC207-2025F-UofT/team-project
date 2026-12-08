package InterfaceAdapter.Homepage;

import InterfaceAdapter.State;
import InterfaceAdapter.ViewModel;
import InterfaceAdapter.ViewModelListener;

import java.util.ArrayList;
import java.util.List;

public class HomepageViewModel implements ViewModel {
    public static final String VIEW_NAME = "homepage";

    private final List<ViewModelListener> listeners = new ArrayList<>();
    private HomepageState state = new HomepageState();

    public HomepageState getState() {
        return state;
    }

    @Override
    public void setState(State state) {
        this.state = (HomepageState) state;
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
