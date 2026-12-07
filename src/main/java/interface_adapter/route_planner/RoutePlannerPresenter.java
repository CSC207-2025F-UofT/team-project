package interface_adapter.route_planner;

import entity.Geolocation;
import use_case.add_waypoint.AddWaypointOutputBoundary;
import use_case.add_waypoint.AddWaypointOutputData;
import use_case.look_up_place_name.LookUpPlaceNameOutputBoundary;
import use_case.look_up_place_name.LookUpPlaceNameOutputData;
import use_case.move_waypoint.MoveWaypointOutputBoundary;
import use_case.move_waypoint.MoveWaypointOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Presenter for the route planner screen: turns main waypoints and their place names into what the list and pins show.
public class RoutePlannerPresenter
        implements AddWaypointOutputBoundary, MoveWaypointOutputBoundary, LookUpPlaceNameOutputBoundary {

    private final RoutePlannerViewModel viewModel;

    public RoutePlannerPresenter(RoutePlannerViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(AddWaypointOutputData outputData) {
        showWaypoints(outputData.getMainWaypoints());
    }

    @Override
    public void prepareSuccessView(MoveWaypointOutputData outputData) {
        showWaypoints(outputData.getMainWaypoints());
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.getState().setError(errorMessage);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareSuccessView(LookUpPlaceNameOutputData outputData) {
        showPlaceName(outputData.getLatitude(), outputData.getLongitude(), outputData.getPlaceName());
    }

    // No name found, so the coordinates stand in for it.
    @Override
    public void prepareFailView(double latitude, double longitude) {
        showPlaceName(latitude, longitude, String.format(Locale.ROOT, "%.5f, %.5f", latitude, longitude));
    }

    private void showWaypoints(List<Geolocation> mainWaypoints) {
        final List<WaypointItem> items = new ArrayList<>();
        for (int i = 0; i < mainWaypoints.size(); i++) {
            final Geolocation point = mainWaypoints.get(i);
            items.add(new WaypointItem(roleOf(i, mainWaypoints.size()), point.getLatitude(), point.getLongitude()));
        }
        final RoutePlannerState state = viewModel.getState();
        state.setWaypoints(items);
        state.setSaveStatus(null); // the route changed since it was last saved
        state.setError(null);
        viewModel.notifyStateChanged();
    }

    private void showPlaceName(double latitude, double longitude, String placeName) {
        viewModel.getState().setPlaceName(latitude, longitude, placeName);
        viewModel.notifyStateChanged();
    }

    // "Start" for the first waypoint, "End" for the last, "Stop n" in between.
    private static String roleOf(int index, int count) {
        if (index == 0) {
            return "Start";
        }
        else if (index == count - 1) {
            return "End";
        }
        return "Stop " + index;
    }
}
