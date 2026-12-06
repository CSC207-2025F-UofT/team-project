package use_case.find_path;

import entity.GeolocationPoint;
import entity.Route;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

// The Find Path Interactor: routes through the main waypoints and stores the result as the route's path.
public class FindPathInteractor implements FindPathInputBoundary {

    private final Route route;
    private final RoutingDataAccessInterface routingDataAccess;
    private final FindPathOutputBoundary presenter;

    public FindPathInteractor(Route route, RoutingDataAccessInterface routingDataAccess,
                              FindPathOutputBoundary presenter) {
        this.route = route;
        this.routingDataAccess = routingDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        if (!route.hasStartAndFinish()) {
            showPath(List.of());
        }
        else {
            final Optional<List<GeolocationPoint>> path =
                    routingDataAccess.findPath(route.getMainWaypoints(), Instant.now());
            if (path.isPresent()) {
                showPath(path.get());
            }
            else {
                route.setGeolocationPoints(List.of());
                presenter.prepareFailView("No walking route found between these points.");
            }
        }
    }

    private void showPath(List<GeolocationPoint> path) {
        route.setGeolocationPoints(path);
        presenter.prepareSuccessView(new FindPathOutputData(
                path.stream().map(GeolocationPoint::getLocation).collect(Collectors.toList()),
                route.getPathLength(), route.getPathDuration()));
    }
}
