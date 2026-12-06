package interface_adapter.map;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import use_case.map.MapOutputBoundary;
import use_case.map.output_data.*;

public class MapPresenter implements MapOutputBoundary {

    private final MapViewModel viewModel;

    public MapPresenter(MapViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void presentMap(MapOutputData data) {
        prepareWaypoints(data.routes());
        prepareRoutes(data.routes());
        prepareSelectedTripOption(data.selectedTrip());
    }

    @Override
    public void presentTripOptions(TripOptionsOutputData data) {
        prepareTripSelection(data.summaries());
    }

    @Override
    public void presentLocationDetails(LocationDetailsOutputData data) {
        SelectedLocation selectedLocation = new SelectedLocation(data.tripName(), data.latitude(), data.longitude(),
            data.photoId(), data.placeName(), data.time());

        viewModel.getState().setSelectedLocation(selectedLocation);
        viewModel.firePropertyChanged(MapViewModel.SELECTED_LOCATION_PROPERTY);
    }

    @Override
    public void presentError(String message) {
        viewModel.getState().setErrorMessage(message);
        viewModel.firePropertyChanged(MapViewModel.ERROR_PROPERTY);
    }

    private void prepareTripSelection(List<TripSummary> tripSummaries) {
        List<TripOption> tripOptions = new ArrayList<>();
        tripOptions.add(new TripOption(null, "All"));
        List<TripOption> fetchedTripOptions = tripSummaries.stream()
            .map(tripSummary -> new TripOption(tripSummary.id(), tripSummary.name())).toList();
        tripOptions.addAll(fetchedTripOptions);
        viewModel.getState().setTripOptions(tripOptions);
        viewModel.firePropertyChanged(MapViewModel.TRIP_OPTIONS_PROPERTY);
    }

    private void prepareWaypoints(List<TripRoute> routes) {
        List<WaypointData> waypoints = routes.stream()
                .flatMap(route -> route.points().stream())
                .map(point -> new WaypointData(colorFromTripId(point.tripId()), point.tripId(), point.photoId(),
                        point.latitude(), point.longitude()))
                .toList();

        viewModel.getState().setWaypoints(waypoints);
        viewModel.firePropertyChanged(MapViewModel.WAYPOINTS_PROPERTY);
    }

    private void prepareRoutes(List<TripRoute> routes) {
        List<RouteData> routeData = routes.stream()
                .filter(route -> route.points().size() >= 2) // a line needs at least two points
                .map(route -> new RouteData(colorFromTripId(route.tripId()), route.tripId(),
                        route.points().stream().map(p -> new RoutePoint(p.latitude(), p.longitude())).toList()))
                .toList();

        viewModel.getState().setRoutes(routeData);
        viewModel.firePropertyChanged(MapViewModel.ROUTES_PROPERTY);
    }

    private void prepareSelectedTripOption(TripSummary selectedTripSummary) {
        TripOption selectedTripOption = new TripOption(selectedTripSummary.id(), selectedTripSummary.name());
        viewModel.getState().setSelectedTripOption(selectedTripOption);
        viewModel.firePropertyChanged(MapViewModel.SELECTED_TRIP_OPTION_PROPERTY);
    }

    private Color colorFromTripId(String tripId) {
        int hash = tripId.hashCode();

        float hue = Math.floorMod(hash, 360) / 360.0f;
        float saturation = 0.65f;
        float brightness = 0.85f;

        return Color.getHSBColor(hue, saturation, brightness);

    }
}
