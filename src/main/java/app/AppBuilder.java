package app;

import entity.Route;
import interface_adapter.add_waypoint.AddWaypointController;
import interface_adapter.add_waypoint.AddWaypointPresenter;
import use_case.add_waypoint.AddWaypointInputBoundary;
import use_case.add_waypoint.AddWaypointInteractor;
import use_case.add_waypoint.AddWaypointOutputBoundary;
import views.MapView;

import javax.swing.*;

// Builds the application
public class AppBuilder {

    private final Route plannedRoute = new Route("Untitled route");
    private MapView mapView;

    public AppBuilder addMapView() {
        mapView = new MapView();
        return this;
    }

    public AppBuilder addAddWaypointUseCase() {
        final AddWaypointOutputBoundary presenter = new AddWaypointPresenter();
        final AddWaypointInputBoundary interactor = new AddWaypointInteractor(plannedRoute, presenter);
        mapView.setAddWaypointController(new AddWaypointController(interactor));
        return this;
    }

    public JFrame build() {
        final JFrame application = new JFrame("StravaClone");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.add(mapView);
        return application;
    }
}
