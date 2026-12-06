package use_case.add_waypoint;

import entity.Geolocation;
import entity.Route;
import entity.Waypoint;

import java.time.Instant;

// The Add Waypoint Interactor: appends a clicked point, stamped with the time it was added, to the route being planned.
public class AddWaypointInteractor implements AddWaypointInputBoundary {

    private final Route route;
    private final AddWaypointOutputBoundary presenter;

    public AddWaypointInteractor(Route route, AddWaypointOutputBoundary presenter) {
        this.route = route;
        this.presenter = presenter;
    }

    @Override
    public void execute(AddWaypointInputData inputData) {
        final double latitude = inputData.getLatitude();
        final double longitude = inputData.getLongitude();

        if (!Geolocation.isValid(latitude, longitude)) {
            presenter.prepareFailView("That point is outside the map.");
        }
        else {
            route.addWaypoint(new Waypoint(new Geolocation(latitude, longitude), Instant.now()));
            presenter.prepareSuccessView(
                    new AddWaypointOutputData(latitude, longitude, route.getGeolocationPoints().size()));
        }
    }
}
