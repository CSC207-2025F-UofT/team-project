package org.example.citywatch.use_case.road_dashboard;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.TreeSet;

import org.example.citywatch.entity.IncidentSource;
import org.example.citywatch.entity.SavedLocation;
import org.example.citywatch.entity.UserProfile;
import org.example.citywatch.use_case.gateway.DataAccessException;
import org.example.citywatch.use_case.gateway.IncidentCache;
import org.example.citywatch.use_case.gateway.IncidentSnapshot;
import org.example.citywatch.use_case.gateway.ProfileRepository;
import org.example.citywatch.use_case.road_dashboard.RoadDashboardOutputData.State;

public final class RoadDashboardInteractor implements RoadDashboardInputBoundary {
    private final ProfileRepository profiles;
    private final IncidentCache cache;
    private final NearbyRoadRestrictionFilter filter;
    private final RoadRestrictionRanker ranker;
    private final Clock clock;
    private final RoadDashboardOutputBoundary output;

    public RoadDashboardInteractor(ProfileRepository profiles, IncidentCache cache, NearbyRoadRestrictionFilter filter,
            RoadRestrictionRanker ranker, Clock clock, RoadDashboardOutputBoundary output) {
        this.profiles = profiles;
        this.cache = cache;
        this.filter = filter;
        this.ranker = ranker;
        this.clock = clock;
        this.output = output;
    }

    @Override
    public void load(RoadDashboardInputData input) {
        try {
            output.present(buildPage(input));
        } catch (DataAccessException exception){
            output.presentError(exception.getMessage());
        }
    }

    private RoadDashboardOutputData buildPage(RoadDashboardInputData input)
            throws DataAccessException {
        UserProfile profile = profiles.load().orElseGet(() -> UserProfile.empty("local"));
        List<SavedLocation> locations = profile.getSavedLocations();

        // If the selected location was deleted in another tab, switch back to All.
        Optional<String> selectedLocation = input.selectedLocationId.filter(id ->
                locations.stream().anyMatch(location -> location.getId().equals(id)));
        RoadDashboardInputData selection =
                new RoadDashboardInputData(selectedLocation, input.selectedCategory);

        if (locations.isEmpty()) {
            return new RoadDashboardOutputData(State.NO_SAVED_LOCATIONS, selection,
                    locations, List.of(), List.of(), Optional.empty());
        }

        // No snapshot means reports have never loaded. A successful snapshot may be empty.
        Optional<IncidentSnapshot> cached = cache.getLatestSnapshot(IncidentSource.TORONTO_ROAD);
        if (cached.isEmpty()) {
            return new RoadDashboardOutputData(State.REPORTS_NOT_LOADED, selection,
                    locations, input.selectedCategory.map(List::of).orElseGet(List::of),
                    List.of(), Optional.empty());
        }

        // Build the dropdown from the available restriction types. Keep the selected
        // type available even if the latest refresh has zero reports of that type.
        IncidentSnapshot snapshot = cached.get();
        TreeSet<String> categories = new TreeSet<>();
        snapshot.getIncidents().forEach(report -> report.getCategory().ifPresent(categories::add));
        selection.selectedCategory.ifPresent(categories::add);

        // #8 decides which reports qualify. #9 decides their display order.
        // Both use the same clock reading for their recency calculations.
        Instant now = clock.instant();
        var matches = filter.findMatches(profile, snapshot, selection.selectedLocationId,
                selection.selectedCategory, now);
        List<RankedRoadRestriction> ranked = ranker.rank(matches, profile.getPreferences(), now);
        State state = ranked.isEmpty() ? State.NO_MATCHES : State.RESULTS;

        return new RoadDashboardOutputData(state, selection, locations, List.copyOf(categories),
                ranked, Optional.of(snapshot.getRetrievedAt()));
    }
}

