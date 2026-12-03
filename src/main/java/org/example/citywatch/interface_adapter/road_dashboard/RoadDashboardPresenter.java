package org.example.citywatch.interface_adapter.road_dashboard;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import javax.swing.SwingUtilities;

import org.example.citywatch.entity.EffectivePeriod;
import org.example.citywatch.entity.Incident;
import org.example.citywatch.interface_adapter.road_dashboard.RoadDashboardViewModel.Page;
import org.example.citywatch.interface_adapter.road_dashboard.RoadDashboardViewModel.Row;
import org.example.citywatch.use_case.road_dashboard.NearbyRoadRestrictionMatch;
import org.example.citywatch.use_case.road_dashboard.RoadDashboardOutputBoundary;
import org.example.citywatch.use_case.road_dashboard.RoadDashboardOutputData;

public final class RoadDashboardPresenter implements RoadDashboardOutputBoundary {
    private final RoadDashboardViewModel viewModel;
    private final DateTimeFormatter timeFormat;

    public RoadDashboardPresenter(RoadDashboardViewModel viewModel, ZoneId zone) {
        this.viewModel = viewModel;
        timeFormat = DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", Locale.ENGLISH).withZone(zone);
    }

    @Override
    public void present(RoadDashboardOutputData data) {
        // Map each result to a display row while preserving the ranker's order.
        List<Row> rows = data.ranked.stream()
                .map(result -> toRow(result.getMatch()))
                .collect(Collectors.toList());
        Page page = new Page(data, rows, messageFor(data),
                data.lastRetrievedAt.map(timeFormat::format).orElse(""));
        onEventThread(() -> viewModel.showPage(page));
    }

    @Override
    public void presentError(String message) {
        onEventThread(() -> viewModel.showError(message));
    }

    private Row toRow(NearbyRoadRestrictionMatch match) {
        Incident report = match.getIncident();
        String street = report.getStreet().filter(value -> !value.isBlank()).orElse(report.getTitle());

        // Include the times supplied by the source. The reported time is a fallback
        // when there are no start, end, or update times.
        List<String> times = new ArrayList<>();
        for (EffectivePeriod period : report.getEffectivePeriods()) {
            period.getStart().ifPresent(start -> times.add("Starts " + timeFormat.format(start)));
            period.getEnd().ifPresent(end -> times.add("Ends " + timeFormat.format(end)));
        }
        report.getSourceUpdatedAt().ifPresent(updated -> times.add("Updated " + timeFormat.format(updated)));
        if (times.isEmpty()) {
            report.getReportedAt().ifPresent(reported -> times.add("Reported " + timeFormat.format(reported)));
        }

        String timing = times.isEmpty() ? "Time unavailable" : String.join(", ", times);
        String location = Math.round(match.getDistanceMetres()) + " m from "
                + match.getMatchedLocation().getLabel();
        return new Row(street + "  |  Toronto Road Restrictions  |  " + timing + "  |  " + location, match);
    }

    private static String messageFor(RoadDashboardOutputData data) {
        // These cases need distinct messages because the user can take different actions.
        switch (data.state) {
            case NO_SAVED_LOCATIONS:
                return "Add a saved location to see nearby road restrictions.";
            case REPORTS_NOT_LOADED:
                return "Road reports have not loaded yet. Select Refresh to load them.";
            case NO_MATCHES:
                return "No restrictions match these filters.";
            case RESULTS:
                int count = data.ranked.size();
                return count + (count == 1 ? " matching restriction." : " matching restrictions.");
            default:
                throw new IllegalStateException("Unknown dashboard state " + data.state);
        }
    }

    private static void onEventThread(Runnable action) {
        // The interactor runs in the background. Swing controls update on the event thread.
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        } else {
            SwingUtilities.invokeLater(action);
        }
    }
}