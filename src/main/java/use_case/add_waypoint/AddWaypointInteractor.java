package use_case.add_waypoint;

import entity.Geolocation;
import entity.Route;

// The Add Waypoint Interactor: appends a clicked point to the main waypoints of the route being planned.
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
            route.addMainWaypoint(new Geolocation(latitude, longitude));
            presenter.prepareSuccessView(
                    new AddWaypointOutputData(latitude, longitude, route.getMainWaypoints().size()));
        }
    }
}
