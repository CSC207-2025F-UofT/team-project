package interface_adapter.Routine_Access;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class RoutineAccessViewModel {
    public static final String VIEW_NAME = "routine access";
    private RoutineAccessState state = new RoutineAccessState();
    private final List<RoutineAccessViewModelListener> listeners = new ArrayList<>();
    public RoutineAccessState getState() { return state; }
    public void setState(RoutineAccessState state) { this.state = Objects.requireNonNull(state); }
    public void addListener(RoutineAccessViewModelListener listener) { listeners.add(listener); }
    public void notifyStateChanged() {
        for (RoutineAccessViewModelListener listener : listeners) listener.stateChanged();
    }
}

