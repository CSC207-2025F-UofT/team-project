package interface_adapter.navigate;

import interface_adapter.ViewModel;

/**
 * The view model behind the campus map. Fires "state" to redraw the map
 * and "error" when a walk was refused (closed, too tired, ...).
 */
public class MapViewModel extends ViewModel<MapState> {

    public static final String ERROR_PROPERTY = "error";

    public MapViewModel() {
        super("map");
        setState(MapState.empty());
    }
}
