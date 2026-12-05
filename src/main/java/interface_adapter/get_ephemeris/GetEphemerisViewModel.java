package interface_adapter.get_ephemeris;

import java.util.ArrayList;
import java.util.List;

/**
 * View Model for the Get Ephemeris Use Case.
 */
public class GetEphemerisViewModel {

    private GetEphemerisState state = new GetEphemerisState();
    private final List<GetEphemerisViewModelListener> listeners = new ArrayList<>();
    public static final String GET_EPHEMERIS_VIEW_NAME = "get_ephemeris";

    public GetEphemerisState getState() {
        return state;
    }

    public void setState(GetEphemerisState state) {
        this.state = state;
    }

    /**
     * Notifies listeners when the state changes.
     */
    public void notifyStateChanged() {
        for (GetEphemerisViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

    /**
     * Adds a listener to the View Model.
     * @param listener the listener to add
     */
    public void addViewModelListener(GetEphemerisViewModelListener listener) {
        listeners.add(listener);
    }
}
