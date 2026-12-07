package interface_adapter.route_planner;

import use_case.add_waypoint.AddWaypointInputBoundary;
import use_case.add_waypoint.AddWaypointInputData;

// The Controller for the Add Waypoint Use Case.
public class AddWaypointController {

    private final AddWaypointInputBoundary addWaypointInteractor;

    public AddWaypointController(AddWaypointInputBoundary addWaypointInteractor) {
        this.addWaypointInteractor = addWaypointInteractor;
    }

    // Adds the clicked point (in degrees) to the route.
    public void execute(double latitude, double longitude) {
        addWaypointInteractor.execute(new AddWaypointInputData(latitude, longitude));
    }
}
