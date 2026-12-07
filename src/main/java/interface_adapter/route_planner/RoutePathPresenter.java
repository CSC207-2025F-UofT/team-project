package interface_adapter.route_planner;

import use_case.find_path.FindPathOutputBoundary;
import use_case.find_path.FindPathOutputData;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

// Presenter for the Find Path Use Case: the path line and the time/distance summary on the route planner screen.
public class RoutePathPresenter implements FindPathOutputBoundary {

    private final RoutePlannerViewModel viewModel;

    public RoutePathPresenter(RoutePlannerViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(FindPathOutputData outputData) {
        final List<MapPoint> path = outputData.getPath().stream()
                .map(point -> new MapPoint(point.getLatitude(), point.getLongitude()))
                .collect(Collectors.toList());
        final String summary = path.isEmpty() ? null
                : summaryOf(outputData.getDuration(), outputData.getLengthMetres());
        show(path, summary);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        show(List.of(), errorMessage);
    }

    private void show(List<MapPoint> path, String summary) {
        final RoutePlannerState state = viewModel.getState();
        state.setPath(path);
        state.setRouteSummary(summary);
        viewModel.notifyStateChanged();
    }

    // e.g. "Estimated walking time: 1 h 5 min (4.2 km)".
    private static String summaryOf(Duration duration, double metres) {
        final long minutes = Math.max(1, Math.round(duration.getSeconds() / 60.0));
        final String time = minutes < 60 ? minutes + " min" : minutes / 60 + " h " + minutes % 60 + " min";
        return String.format(Locale.ROOT, "Estimated walking time: %s (%.1f km)", time, metres / 1000);
    }
}
