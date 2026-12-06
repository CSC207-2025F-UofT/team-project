package interface_adapter.map;

import interface_adapter.ViewModel;
import interface_adapter.ViewNames;

public class MapViewModel extends ViewModel<MapState> {
    public static final String WAYPOINTS_PROPERTY = "waypoints";
    public static final String ROUTES_PROPERTY = "routes";
    public static final String TRIP_OPTIONS_PROPERTY = "tripOptions";
    public static final String SELECTED_TRIP_OPTION_PROPERTY = "selectedTripOption";
    public static final String SELECTED_LOCATION_PROPERTY = "selectedLocation";
    public static final String ERROR_PROPERTY = "Error";

    public MapViewModel() {
        super(ViewNames.MAP);
        setState(new MapState());
    }
}
