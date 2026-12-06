package interface_adapter.add_waypoint;

import use_case.add_waypoint.AddWaypointOutputBoundary;
import use_case.add_waypoint.AddWaypointOutputData;

// The Presenter for the Add Waypoint Use Case; prints for now, will update the map's View Model later.
public class AddWaypointPresenter implements AddWaypointOutputBoundary {

    @Override
    public void prepareSuccessView(AddWaypointOutputData outputData) {
        System.out.println("Waypoint " + outputData.getWaypointCount() + ": "
                + outputData.getLatitude() + ", " + outputData.getLongitude());
    }

    @Override
    public void prepareFailView(String errorMessage) {
        System.out.println("Could not add waypoint: " + errorMessage);
    }
}
