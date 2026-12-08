package use_case.save_route;

import entity.Route;

import java.io.IOException;

// The Save Route Interactor: names the planned route and stores it; saving it again updates the stored copy.
public class SaveRouteInteractor implements SaveRouteInputBoundary {

    private final Route route;
    private final SaveRouteDataAccessInterface routeDataAccess;
    private final SaveRouteOutputBoundary presenter;

    public SaveRouteInteractor(Route route, SaveRouteDataAccessInterface routeDataAccess,
                               SaveRouteOutputBoundary presenter) {
        this.route = route;
        this.routeDataAccess = routeDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(SaveRouteInputData inputData) {
        final String name = inputData.getName().trim();

        if (name.isEmpty()) {
            presenter.prepareFailView("Give the route a name to save it.");
        }
        else if (route.getGeolocationPoints().isEmpty()) {
            presenter.prepareFailView("Plan a route with a start and an end before saving.");
        }
        else {
            route.setName(name);
            try {
                route.setId(routeDataAccess.save(route, inputData.getUsername()));
                presenter.prepareSuccessView(new SaveRouteOutputData(route.getId(), name));
            }
            catch (IOException e) {
                presenter.prepareFailView("Could not save the route: " + e.getMessage());
            }
        }
    }
}
