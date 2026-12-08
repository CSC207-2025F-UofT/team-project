package use_case.move_waypoint;

import entity.Route;

// The Move Waypoint Interactor: changes the order of the route's main waypoints.
public class MoveWaypointInteractor implements MoveWaypointInputBoundary {

    private final Route route;
    private final MoveWaypointOutputBoundary presenter;

    public MoveWaypointInteractor(Route route, MoveWaypointOutputBoundary presenter) {
        this.route = route;
        this.presenter = presenter;
    }

    @Override
    public void execute(MoveWaypointInputData inputData) {
        final int fromIndex = inputData.getFromIndex();
        final int toIndex = inputData.getToIndex();

        if (!route.hasMainWaypointAt(fromIndex) || !route.hasMainWaypointAt(toIndex)) {
            presenter.prepareFailView("There is no waypoint at that position.");
        }
        else {
            route.moveMainWaypoint(fromIndex, toIndex);
            presenter.prepareSuccessView(new MoveWaypointOutputData(route.getMainWaypoints()));
        }
    }
}
