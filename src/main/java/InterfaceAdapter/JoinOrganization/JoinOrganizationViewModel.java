package InterfaceAdapter.JoinOrganization;

import InterfaceAdapter.ViewModel;
import InterfaceAdapter.ViewModelListener;
import InterfaceAdapter.State;

import java.util.List;
import java.util.ArrayList;

public class JoinOrganizationViewModel implements ViewModel{
    public static final String VIEW_NAME = "join_org";
    private final List<ViewModelListener> listeners = new ArrayList<>();

    private State state = new JoinOrganizationState();

    @Override
    public State getState() {
        return this.state;
    }

    @Override 
    public void setState(State state) {
        this.state = state;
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
