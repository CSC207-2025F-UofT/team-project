package app;

import data_access.BRouterRoutingDataAccessObject;
import data_access.MongoRouteDataAccessObject;
import data_access.NominatimPlaceNameDataAccessObject;
import entity.Route;
import interface_adapter.route_planner.AddWaypointController;
import interface_adapter.route_planner.FindPathController;
import interface_adapter.route_planner.LookUpPlaceNameController;
import interface_adapter.route_planner.MoveWaypointController;
import interface_adapter.route_planner.RoutePathPresenter;
import interface_adapter.route_planner.RoutePlannerPresenter;
import interface_adapter.route_planner.RoutePlannerViewModel;
import interface_adapter.route_planner.SaveRouteController;
import interface_adapter.route_planner.SaveRoutePresenter;
import use_case.add_waypoint.AddWaypointInputBoundary;
import use_case.add_waypoint.AddWaypointInteractor;
import use_case.find_path.FindPathInputBoundary;
import use_case.find_path.FindPathInteractor;
import use_case.look_up_place_name.LookUpPlaceNameInputBoundary;
import use_case.look_up_place_name.LookUpPlaceNameInteractor;
import use_case.move_waypoint.MoveWaypointInputBoundary;
import use_case.move_waypoint.MoveWaypointInteractor;
import use_case.save_route.SaveRouteInputBoundary;
import use_case.save_route.SaveRouteInteractor;
import views.MapView;

import javax.swing.*;

// Builds the application
public class AppBuilder {

    private final Route plannedRoute = new Route("Untitled route");
    private RoutePlannerViewModel routePlannerViewModel;
    private MapView mapView;

    public AppBuilder addMapView() {
        routePlannerViewModel = new RoutePlannerViewModel();
        mapView = new MapView(routePlannerViewModel);
        return this;
    }

    public AppBuilder addAddWaypointUseCase() {
        final AddWaypointInputBoundary interactor =
                new AddWaypointInteractor(plannedRoute, new RoutePlannerPresenter(routePlannerViewModel));
        mapView.setAddWaypointController(new AddWaypointController(interactor));
        return this;
    }

    public AppBuilder addMoveWaypointUseCase() {
        final MoveWaypointInputBoundary interactor =
                new MoveWaypointInteractor(plannedRoute, new RoutePlannerPresenter(routePlannerViewModel));
        mapView.setMoveWaypointController(new MoveWaypointController(interactor));
        return this;
    }

    public AppBuilder addFindPathUseCase() {
        final FindPathInputBoundary interactor = new FindPathInteractor(plannedRoute,
                new BRouterRoutingDataAccessObject(), new RoutePathPresenter(routePlannerViewModel));
        mapView.setFindPathController(new FindPathController(interactor));
        return this;
    }

    public AppBuilder addLookUpPlaceNameUseCase() {
        final LookUpPlaceNameInputBoundary interactor = new LookUpPlaceNameInteractor(
                new NominatimPlaceNameDataAccessObject(), new RoutePlannerPresenter(routePlannerViewModel));
        mapView.setLookUpPlaceNameController(new LookUpPlaceNameController(interactor));
        return this;
    }

    public AppBuilder addSaveRouteUseCase() {
        final SaveRouteInputBoundary interactor = new SaveRouteInteractor(plannedRoute,
                new MongoRouteDataAccessObject(System.getenv("MONGO_URI")),
                new SaveRoutePresenter(routePlannerViewModel));
        mapView.setSaveRouteController(new SaveRouteController(interactor));
        return this;
    }

    public JFrame build() {
        final JFrame application = new JFrame("StravaClone");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.add(mapView);
        return application;
    }
}
