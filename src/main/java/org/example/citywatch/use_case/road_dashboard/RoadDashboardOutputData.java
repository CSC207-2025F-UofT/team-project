package org.example.citywatch.use_case.road_dashboard;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.example.citywatch.entity.SavedLocation;

public final class RoadDashboardOutputData {
    // Each state gets its own message in the presenter.
    public enum State {
        NO_SAVED_LOCATIONS, REPORTS_NOT_LOADED, NO_MATCHES, RESULTS
    }

    public final State state;
    public final RoadDashboardInputData selection;
    public final List<SavedLocation> locations;
    public final List<String> categories;
    public final List<RankedRoadRestriction> ranked;
    public final Optional<Instant> lastRetrievedAt;

    RoadDashboardOutputData(State state, RoadDashboardInputData selection,
                            List<SavedLocation> locations, List<String> categories,
                            List<RankedRoadRestriction> ranked, Optional<Instant> lastRetrievedAt) {
        this.state = state;
        this.selection = selection;

        // Give the presenter a stable copy of each list for this load.
        this.locations = List.copyOf(locations);
        this.categories = List.copyOf(categories);
        this.ranked = List.copyOf(ranked);
        this.lastRetrievedAt = lastRetrievedAt;
    }
}