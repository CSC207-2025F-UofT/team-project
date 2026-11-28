package interface_adapter.map;

import com.drew.lang.annotations.Nullable;
import use_case.map.MapInputBoundary;
import use_case.map.input_data.SelectWaypointInputData;
import use_case.map.input_data.SelectedTripInputData;
import view.map.waypoints.PhotoLocationWaypoint;

public class MapController {

    private final MapInputBoundary interactor;

    public MapController(MapInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void selectTrip(TripOption tripOption) {
        if (tripOption == null){
            interactor.selectTrip(new SelectedTripInputData(null));
        } else {
            interactor.selectTrip(new SelectedTripInputData(tripOption.id()));
        }
    }

    public void updateTripOptions() {
        interactor.updateTripOptions();
    }

    public void selectWaypoint(PhotoLocationWaypoint waypoint){
        interactor.selectWaypoint(new SelectWaypointInputData(waypoint.getTripId(),waypoint.getPhotoId()));
    }
}
